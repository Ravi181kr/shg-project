package com.shg.shg_api.service;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.shg.shg_api.entity.ShgMember;
import com.shg.shg_api.repository.ShgMemberRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ShgSyncService {

    private final Sheets sheets;
    private final ShgMemberRepository repository;

    @Value("${google.sheets.spreadsheet-id}")
    private String spreadsheetId;

    @Value("${google.sheets.range}")
    private String range;

    // Stop if more than 10% of existing records would be deleted.
    @Value("${google.sheets.sync.max-delete-ratio:0.10}")
    private double maxDeleteRatio;

    public ShgSyncService(Sheets sheets, ShgMemberRepository repository) {
        this.sheets = sheets;
        this.repository = repository;
    }

    @Transactional(rollbackFor = Exception.class)
    public SyncResult syncFromGoogleSheet() throws IOException {

        // Read the sheet before making any database changes.
        ValueRange response = sheets.spreadsheets()
                .values()
                .get(spreadsheetId, range)
                .execute();

        List<List<Object>> rows = response.getValues();

        // An empty API response must never mean "delete everything".
        if (rows == null || rows.isEmpty()) {
            throw new IllegalStateException(
                    "Google Sheet returned no rows. Sync stopped; database was not changed.");
        }

        validateHeaders(rows.get(0));

        // Validate all rows before writing to MySQL.
        Map<String, Integer> firstOccurrence = new HashMap<>();
        List<SheetRow> validRows = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int skipped = 0;

        for (int i = 1; i < rows.size(); i++) {
            List<Object> row = rows.get(i);
            int sheetRowNumber = i + 1;

            String branch = cell(row, 0);
            String shgName = cell(row, 1);
            String voName = cell(row, 2);
            String accountNo = cell(row, 3);
            String cmName = cell(row, 4);
            String bkName = cell(row, 5);
            String villageName = cell(row, 6);
            String panchayatName = cell(row, 7);

            if (branch.isBlank() && shgName.isBlank() && voName.isBlank()
                    && accountNo.isBlank() && cmName.isBlank()
                    && bkName.isBlank() && villageName.isBlank()
                    && panchayatName.isBlank()) {
                skipped++;
                continue;
            }

            if (accountNo.isBlank()) {
                errors.add("Missing ACCOUNT_NO at row " + sheetRowNumber);
                continue;
            }

            Integer firstRow = firstOccurrence.putIfAbsent(accountNo, sheetRowNumber);
            if (firstRow != null) {
                errors.add("Duplicate ACCOUNT_NO " + accountNo
                        + " at rows " + firstRow + " and " + sheetRowNumber);
                continue;
            }

            validRows.add(new SheetRow(branch, shgName, voName, accountNo,
                    cmName, bkName, villageName, panchayatName));
        }

        if (!errors.isEmpty()) {
            String report = String.join("\n", errors);
            if (errors.size() > 50) {
                report += "\n...and " + (errors.size() - 50) + " more validation errors.";
            }
            throw new IllegalArgumentException(
                    "Google Sheet validation failed. " + errors.size()
                            + " problem(s) found:\n" + report);
        }

        // A header-only or all-blank sheet must not delete the database.
        if (validRows.isEmpty()) {
            throw new IllegalStateException(
                    "Google Sheet contains no valid SHG records. "
                            + "Sync stopped; database was not changed.");
        }

        // Load existing records once and compare using account_no.
        List<ShgMember> existingMembers = repository.findAll();
        Map<String, ShgMember> existingByAccountNo = new HashMap<>();
        for (ShgMember member : existingMembers) {
            existingByAccountNo.put(member.getAccountNo(), member);
        }

        Set<String> sheetAccountNumbers = new HashSet<>();
        for (SheetRow data : validRows) {
            sheetAccountNumbers.add(data.accountNo());
        }

        // Find database records no longer present in the validated sheet.
        List<ShgMember> membersToDelete = new ArrayList<>();
        for (ShgMember existing : existingMembers) {
            if (!sheetAccountNumbers.contains(existing.getAccountNo())) {
                membersToDelete.add(existing);
            }
        }

        // Guard against a suddenly shortened/incomplete spreadsheet.
        if (maxDeleteRatio < 0.0 || maxDeleteRatio > 1.0) {
            throw new IllegalStateException(
                    "google.sheets.sync.max-delete-ratio must be between 0.0 and 1.0.");
        }

        if (!existingMembers.isEmpty()) {
            double deleteRatio = (double) membersToDelete.size() / existingMembers.size();
            if (deleteRatio > maxDeleteRatio) {
                throw new IllegalStateException(
                        "Deletion safety check stopped synchronization. "
                                + membersToDelete.size() + " of " + existingMembers.size()
                                + " database records would be deleted ("
                                + String.format(Locale.ROOT, "%.1f", deleteRatio * 100)
                                + "%). The configured maximum is "
                                + String.format(Locale.ROOT, "%.1f", maxDeleteRatio * 100)
                                + "%. Verify the Google Sheet before changing the safety limit.");
            }
        }

        // Insert new records and update matching account numbers.
        int inserted = 0;
        int updated = 0;

        for (SheetRow data : validRows) {
            ShgMember member = existingByAccountNo.get(data.accountNo());
            boolean isNew = member == null;

            if (isNew) {
                member = new ShgMember();
            }

            member.setBranch(data.branch());
            member.setShgName(data.shgName());
            member.setVoName(data.voName());
            member.setAccountNo(data.accountNo());
            member.setCmName(data.cmName());
            member.setBkName(data.bkName());
            member.setVillageName(data.villageName());
            member.setPanchayatName(data.panchayatName());

            repository.save(member);

            if (isNew) {
                inserted++;
            } else {
                updated++;
            }
        }

        // Delete stale database rows inside the same transaction.
        if (!membersToDelete.isEmpty()) {
            repository.deleteAll(membersToDelete);
        }

        repository.flush();

        return new SyncResult(inserted, updated, membersToDelete.size(), skipped);
    }

    private String cell(List<Object> row, int index) {
        if (row == null || index >= row.size() || row.get(index) == null) {
            return "";
        }
        Object value = row.get(index);
        if (value instanceof Number) {
            return new BigDecimal(value.toString())
                    .stripTrailingZeros()
                    .toPlainString();
        }
        return value.toString().trim();
    }

    private void validateHeaders(List<Object> headers) {
        String[] expected = {
                "BRANCH", "SHG NAME", "NAME OF VO", "ACCOUNT_NO",
                "CM NAME", "BK NAME", "VILLAGE NAME", "PANCHAYAT NAME"
        };

        for (int i = 0; i < expected.length; i++) {
            String actual = cell(headers, i)
                    .replaceAll("\\s+", " ")
                    .toUpperCase(Locale.ROOT);

            if (!expected[i].equals(actual)) {
                throw new IllegalArgumentException(
                        "Invalid heading in column " + (i + 1)
                                + ". Expected: " + expected[i] + ", Found: " + actual);
            }
        }
    }

    private record SheetRow(
            String branch,
            String shgName,
            String voName,
            String accountNo,
            String cmName,
            String bkName,
            String villageName,
            String panchayatName) {
    }

    public record SyncResult(int inserted, int updated, int deleted, int skipped) {
    }
}
