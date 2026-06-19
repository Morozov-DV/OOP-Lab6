package com.example.library.controller;

import com.example.library.dto.GcLoadResult;
import com.example.library.service.GcProfilingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Перевіряє REST endpoint запуску профілювання.
 */
@WebMvcTest(GcProfilingController.class)
class GcProfilingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GcProfilingService profilingService;

    @Test
    void shouldReturnLoadResult() throws Exception {
        when(profilingService.runLoad(any()))
                .thenReturn(new GcLoadResult(
                        1,
                        11,
                        10,
                        100,
                        0,
                        10,
                        20,
                        128 * 1024 * 1024L,
                        List.of()
                ));

        mockMvc.perform(post("/profiling/gc/run")
                        .contentType("application/json")
                        .content("""
                                {
                                  "cycles": 2,
                                  "objectsPerCycle": 50,
                                  "payloadSizeKb": 1,
                                  "persistToDatabase": false,
                                  "requestGcAfterCycle": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdObjects").value(100))
                .andExpect(jsonPath("$.durationMs").value(10));
    }
}
