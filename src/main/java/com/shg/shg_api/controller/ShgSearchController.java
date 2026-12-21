
package com.shg.shg_api.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shg.shg_api.entity.ShgMember;
import com.shg.shg_api.repository.ShgMemberRepository;

@RestController
@RequestMapping("/api/shg")
@CrossOrigin(origins = "*")
public class ShgSearchController {

    private final ShgMemberRepository repository;

    public ShgSearchController(ShgMemberRepository repository) {
        this.repository = repository;
    }

    // Search by account number or SHG name
    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(required = false) String accountNo,
            @RequestParam(required = false) String shgName) {

        if (accountNo != null && !accountNo.isBlank()) {

            Optional<ShgMember> result =
                    repository.findByAccountNo(accountNo.trim());

            return result
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        }

        if (shgName != null && !shgName.isBlank()) {

            List<ShgMember> results =
                    repository.findByShgNameContainingIgnoreCase(
                            shgName.trim());

            return ResponseEntity.ok(results);
        }

        return ResponseEntity.badRequest().build();
    }

    // Get all SHG records (testing only)
    @GetMapping("/all")
    public List<ShgMember> getAllRecords() {
        return repository.findAll();
    }
}
