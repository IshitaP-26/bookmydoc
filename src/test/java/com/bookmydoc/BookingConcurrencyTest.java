package com.bookmydoc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookmydoc.dto.BookingRequest;
import com.bookmydoc.exception.ConflictException;
import com.bookmydoc.service.AppointmentService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Runs against a real PostgreSQL. Skipped if Docker is not available. */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class BookingConcurrencyTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired AppointmentService service;

    @Test
    void onlyOneOfManySimultaneousRequestsGetsTheSlot() throws Exception {
        var request = new BookingRequest(1L, 1L, LocalDate.now().plusDays(30).atTime(10, 0));
        int threads = 10;
        var start = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(threads);
        var results = new ArrayList<Future<Boolean>>();

        for (int i = 0; i < threads; i++) {
            results.add(pool.submit(() -> {
                start.await();
                try {
                    service.book(request);
                    return true;
                } catch (ConflictException e) {
                    return false;
                }
            }));
        }
        start.countDown(); // release all threads together

        int booked = 0;
        for (var result : results) {
            if (result.get(30, TimeUnit.SECONDS)) booked++;
        }
        pool.shutdown();

        assertEquals(1, booked);
    }
}