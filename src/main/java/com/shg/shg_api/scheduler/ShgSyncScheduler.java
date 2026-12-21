
package com.shg.shg_api.scheduler;

import com.shg.shg_api.service.ShgSyncService;
import com.shg.shg_api.service.ShgSyncService.SyncResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ShgSyncScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(ShgSyncScheduler.class);

    private final ShgSyncService syncService;

    public ShgSyncScheduler(ShgSyncService syncService) {
        this.syncService = syncService;
    }

    // First sync after 10 seconds.
    // Subsequent syncs after every 15 minutes.
    @Scheduled(
        initialDelay = 10000,
        fixedDelay = 900000
    )
    public void automaticSync() {

        try {

            SyncResult result =
                    syncService.syncFromGoogleSheet();

        log.info(
            "SHG Sync Successful: Inserted={}, Updated={}, Deleted={}, Skipped={}",
            result.inserted(),
            result.updated(),
            result.deleted(),
            result.skipped()
        );

        } catch (Exception e) {

            log.error(
                "SHG Google Sheets synchronization failed",
                e
            );
        }
    }
}
