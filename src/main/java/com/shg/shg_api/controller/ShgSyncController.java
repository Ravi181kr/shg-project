
package com.shg.shg_api.controller;

import com.shg.shg_api.service.ShgSyncService;
import com.shg.shg_api.service.ShgSyncService.SyncResult;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class ShgSyncController {

    private final ShgSyncService syncService;

    public ShgSyncController(ShgSyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping("/sync")
    public SyncResult sync() throws IOException {

        return syncService.syncFromGoogleSheet();
    }
}
