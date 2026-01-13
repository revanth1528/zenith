package com.hackathon.zenith;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.List;

@RestController
public class ChaosController {

    private static final Logger logger = LoggerFactory.getLogger(ChaosController.class);
    private static final List<String> MEMORY_LEAK_LIST = new ArrayList<>();

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void init() {
        // Create an alias for the sleep function in H2
        jdbcTemplate.execute("CREATE ALIAS IF NOT EXISTS SLEEP FOR \"com.hackathon.zenith.ChaosController.dbSleep\"");
    }

    public static void dbSleep(long millis) throws InterruptedException {
        Thread.sleep(millis);
    }

    @GetMapping("/chaos/latency")
    public String latency(@RequestParam(defaultValue = "5") int seconds) {
        try {
            logger.warn("Processing heavy request... Sleeping for {} seconds", seconds);
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Latency simulation interrupted", e);
        }
        return "Waited for " + seconds + " seconds";
    }

    @GetMapping("/chaos/exception")
    public String exception() {
        logger.error("Simulating critical service failure", new RuntimeException("Critical Service Failure"));
        throw new RuntimeException("Critical Service Failure");
    }

    @GetMapping("/chaos/npe")
    public String npe() {
        try {
            String nullString = null;
            return String.valueOf(nullString.length());
        } catch (NullPointerException e) {
            logger.error("Caught expected NPE for simulation", e);
            throw e;
        }
    }

    @GetMapping("/chaos/cpu")
    public String cpu() {
        logger.info("Starting CPU spike simulation for 10 seconds...");
        long endTime = System.currentTimeMillis() + 10000;
        long counter = 0;
        while (System.currentTimeMillis() < endTime) {
            counter++;
            Math.sqrt(counter); // Burn CPU
        }
        logger.info("CPU spike simulation finished. Operations: {}", counter);
        return "CPU spike finished";
    }

    @GetMapping("/chaos/memory")
    public String memory() {
        logger.warn("Simulating memory leak...");
        try {
            for (int i = 0; i < 100000; i++) {
                MEMORY_LEAK_LIST.add("LargeStringObject-" + i + "-" + System.nanoTime());
            }
        } catch (OutOfMemoryError e) {
            logger.error("OOM triggered!", e);
            MEMORY_LEAK_LIST.clear(); // Recover
            throw e;
        }
        return "Added objects to memory. Current list size: " + MEMORY_LEAK_LIST.size();
    }

    @GetMapping("/chaos/deadlock")
    public String deadlock() {
        logger.warn("Simulating deadlock...");
        Object lock1 = new Object();
        Object lock2 = new Object();

        Thread t1 = new Thread(() -> {
            synchronized (lock1) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
                synchronized (lock2) {
                    System.out.println("Thread 1 acquired lock 2");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lock2) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
                synchronized (lock1) {
                    System.out.println("Thread 2 acquired lock 1");
                }
            }
        });

        t1.start();
        t2.start();

        logger.error("Deadlock threads spawned. Application may hang partially.");
        return "Deadlock simulation started";
    }

    @GetMapping("/chaos/db-timeout")
    public String dbTimeout() {
        logger.warn("Simulating DB timeout by forcing DB to sleep...");
        try {
            // Force the DB to sleep for 10 seconds, blocking the connection
            jdbcTemplate.execute("CALL SLEEP(10000)");
        } catch (Exception e) {
            // Ignore DB errors after timeout simulation, we want to throw our custom one or
            // just show it happened
        }

        DatabaseConnectionTimeoutException ex = new DatabaseConnectionTimeoutException(
                "Simulated DB Timeout after blocking wait");
        logger.error("Simulating DB timeout exception", ex);
        throw ex;
    }
}
