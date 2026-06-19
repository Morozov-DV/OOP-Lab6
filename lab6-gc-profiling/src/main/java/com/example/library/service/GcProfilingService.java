package com.example.library.service;

import com.example.library.dto.GcLoadRequest;
import com.example.library.dto.GcLoadResult;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Створює та звільняє великі обсяги тимчасових об'єктів Book.
 *
 * Мета — створити кероване навантаження на heap і garbage collector,
 * щоб порівнювати частоту та тривалість GC-пауз за різних -Xmx.
 */
@Service
public class GcProfilingService {

    private final BookRepository repository;

    public GcProfilingService(BookRepository repository) {
        this.repository = repository;
    }

    public GcLoadResult runLoad(GcLoadRequest rawRequest) {
        GcLoadRequest request = rawRequest.normalized();

        long started = System.currentTimeMillis();
        long before = usedMemory();
        long createdObjects = 0;

        List<GcLoadResult.CycleResult> cycleResults = new ArrayList<>();

        for (int cycle = 1; cycle <= request.cycles(); cycle++) {
            long cycleStarted = System.currentTimeMillis();
            long usedBefore = usedMemory();

            List<Book> temporaryBooks =
                    new ArrayList<>(request.objectsPerCycle());

            String payload = "X".repeat(request.payloadSizeKb() * 1024);

            for (int i = 0; i < request.objectsPerCycle(); i++) {
                Book book = new Book(
                        "Книга " + cycle + "-" + i,
                        "Автор " + (i % 100),
                        payload + i
                );

                temporaryBooks.add(book);
                createdObjects++;
            }

            long usedAfterAllocation = usedMemory();

            if (request.persistToDatabase()) {
                repository.saveAll(temporaryBooks);
                repository.flush();
            }

            // Видаляємо сильні посилання, після чого об'єкти можуть бути
            // очищені garbage collector.
            temporaryBooks.clear();
            temporaryBooks = null;

            if (request.requestGcAfterCycle()) {
                // Це лише запит до JVM, а не гарантія негайного GC.
                System.gc();
                sleepQuietly(100);
            }

            long usedAfterRelease = usedMemory();
            long cycleDuration =
                    System.currentTimeMillis() - cycleStarted;

            cycleResults.add(new GcLoadResult.CycleResult(
                    cycle,
                    cycleDuration,
                    usedBefore,
                    usedAfterAllocation,
                    usedAfterRelease
            ));
        }

        long finished = System.currentTimeMillis();

        return new GcLoadResult(
                started,
                finished,
                finished - started,
                createdObjects,
                repository.count(),
                before,
                usedMemory(),
                Runtime.getRuntime().maxMemory(),
                List.copyOf(cycleResults)
        );
    }

    private long usedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
