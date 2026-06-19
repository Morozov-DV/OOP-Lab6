package com.example.library.service;

import com.example.library.dto.GcLoadRequest;
import com.example.library.repository.BookRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Перевіряє бізнес-логіку створення тимчасових об'єктів.
 */
class GcProfilingServiceTest {

    @Test
    void shouldCreateRequestedNumberOfObjects() {
        BookRepository repository = mock(BookRepository.class);
        when(repository.count()).thenReturn(0L);

        GcProfilingService service =
                new GcProfilingService(repository);

        var result = service.runLoad(
                new GcLoadRequest(
                        2,
                        10,
                        1,
                        false,
                        false
                )
        );

        assertThat(result.createdObjects()).isEqualTo(20);
        assertThat(result.cycles()).hasSize(2);
        verify(repository, never()).saveAll(any());
    }

    @Test
    void shouldNormalizeUnsafeParameters() {
        BookRepository repository = mock(BookRepository.class);
        when(repository.count()).thenReturn(0L);

        GcProfilingService service =
                new GcProfilingService(repository);

        var result = service.runLoad(
                new GcLoadRequest(
                        0,
                        0,
                        0,
                        false,
                        false
                )
        );

        assertThat(result.createdObjects()).isEqualTo(1);
        assertThat(result.cycles()).hasSize(1);
    }
}
