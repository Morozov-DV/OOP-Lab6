package com.example.library.controller;

import com.example.library.dto.GcLoadRequest;
import com.example.library.dto.GcLoadResult;
import com.example.library.service.GcProfilingService;
import org.springframework.web.bind.annotation.*;

/**
 * REST API для запуску контрольованого GC-навантаження.
 */
@RestController
@RequestMapping("/profiling/gc")
public class GcProfilingController {

    private final GcProfilingService profilingService;

    public GcProfilingController(
            GcProfilingService profilingService) {
        this.profilingService = profilingService;
    }

    @PostMapping("/run")
    public GcLoadResult run(@RequestBody GcLoadRequest request) {
        return profilingService.runLoad(request);
    }
}
