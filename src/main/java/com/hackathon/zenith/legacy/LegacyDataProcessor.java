package com.hackathon.zenith.legacy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ConcurrentHashMap;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Legacy Operations", description = "Endpoints for processing legacy data structures and synchronization")
public class LegacyDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(LegacyDataProcessor.class);
    // Mimic a cache for memory leak
    private static final List<byte[]> L2_CACHE_BUFFER = new ArrayList<>();

    @Autowired
    private JdbcTemplate analyticsTemplate; // Renamed for obfuscation

    @PostConstruct
    public void init() {
        // Registering a "legacy" SQL function for compatibility
        analyticsTemplate.execute(
                "CREATE ALIAS IF NOT EXISTS LEGACY_WAIT_PROC FOR \"com.hackathon.zenith.legacy.LegacyDataProcessor.simulateDataFetch\"");
    }

    // Obfuscated name for dbSleep
    public static void simulateDataFetch(long millis) throws InterruptedException {
        Thread.sleep(millis);
    }

    @GetMapping("/sync/metadata")
    @Operation(summary = "Synchronize Metadata", description = "Synchronizes user metadata with upstream legacy providers.")
    public String syncMetadata(@RequestParam(defaultValue = "5") int partitionDepth) {
        long startTime = System.currentTimeMillis();
        logger.info("Starting metadata synchronization for partition depth: {}", partitionDepth);

        // Fake extensive calculation
        long fibValue = calculateFibonacci(partitionDepth + 20);

        try {
            // Mimic network latency for sync
            long sleepTime = partitionDepth * 1000L;
            logger.debug("Waiting for upstream sync ack... ({}ms)", sleepTime);
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Sync interrupted during handshake");
        }

        long duration = System.currentTimeMillis() - startTime;
        return String.format("Metadata sync complete. Processed %d records in %dms. Checksum: %d", partitionDepth * 100,
                duration, fibValue);
    }

    private long calculateFibonacci(int n) {
        if (n <= 1)
            return n;
        return calculateFibonacci(n - 1) + calculateFibonacci(n - 2);
    }

    @GetMapping("/invoice/validate")
    @Operation(summary = "Validate Invoice", description = "Validates invoice XML schema against legacy rules.")
    public String validateInvoice() {
        logger.info("Initiating schema validation for inbound invoice batch.");
        // Simulate complex validation logic failure
        if (System.currentTimeMillis() % 2 != 0 || true) { // Always fails
            logger.error("Schema validation failed: Deprecated header version detected.");
            throw new RuntimeException(
                    "ConfigurationMismatchException: Invalid schema version in deprecated header [X-LEGACY-INV-09]");
        }
        return "Invoice Validated";
    }

    @GetMapping("/user/preferences")
    @Operation(summary = "Get User Preferences", description = "Retrieves user preference blob from legacy context architecture.")
    public String getUserPreferences() {
        logger.debug("Fetching user context from legacy storage adapter.");
        try {
            return retrieveContext(null);
        } catch (NullPointerException e) {
            logger.error("Legacy context adapter encountered null reference during hydration", e);
            throw e;
        }
    }

    private String retrieveContext(String contextId) {
        // Obfuscated NPE trigger
        return "Context: " + contextId.toUpperCase();
    }

    @GetMapping("/crypto/sign")
    @Operation(summary = "Sign Payload", description = "Generates RSA signature for secure legacy payloads.")
    public String signPayload() {
        logger.info("Starting cryptographic signature generation sequence.");
        long endTime = System.currentTimeMillis() + 10000;
        long ops = 0;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            while (System.currentTimeMillis() < endTime) {
                byte[] hash = digest.digest(("LegacyPayloadSequence-" + ops).getBytes());
                ops++;
                // Busy wait
                Math.pow(Math.sqrt(ops), 2.5);
            }
        } catch (NoSuchAlgorithmException e) {
            logger.error("Crypto algorithm missing", e);
        }
        logger.info("Signature generation complete. Operations: {}", ops);
        return "Payload signed. KeyID: RSA-4096-LEGACY";
    }

    @GetMapping("/cache/hydration")
    @Operation(summary = "Hydrate L2 Cache", description = "Pre-warms the L2 data cache with historical transaction records.")
    public String hydrateCache() {
        logger.warn("Starting L2 cache hydration process (High Memory Usage Expected)...");
        try {
            for (int i = 0; i < 50000; i++) {
                // creating 1KB blocks
                byte[] dataBlock = new byte[1024];
                L2_CACHE_BUFFER.add(dataBlock);
            }
        } catch (OutOfMemoryError e) {
            logger.error("L2 Cache hydration failed - Memory Limit Exceeded", e);
            L2_CACHE_BUFFER.clear();
            throw e;
        }
        return "Cache hydrated. Current Buffer Size: " + (L2_CACHE_BUFFER.size() * 1024 / 1024) + " MB";
    }

    @GetMapping("/transaction/process")
    @Operation(summary = "Process Transaction", description = "Executes two-phase commit for inter-bank legacy transactions.")
    public String processTransaction() {
        logger.info("Initiating 2PC for transaction batch #9982...");
        Object ledgerA = new Object();
        Object ledgerB = new Object();

        Thread t1 = new Thread(() -> {
            synchronized (ledgerA) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
                synchronized (ledgerB) {
                    System.out.println("Ledger A sync complete");
                }
            }
        }, "Transaction-Worker-1");

        Thread t2 = new Thread(() -> {
            synchronized (ledgerB) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
                synchronized (ledgerA) {
                    System.out.println("Ledger B sync complete");
                }
            }
        }, "Transaction-Worker-2");

        t1.start();
        t2.start();

        logger.error("Transaction deadlock detected in settlement phase. Manual intervention required.");
        return "Transaction processing initiated (Async)";
    }

    @GetMapping("/analytics/report/quarterly")
    @Operation(summary = "Generate Quarterly Report", description = "Triggers blocking generation of quarterly analytics report from Data Warehouse.")
    public String generateQuarterlyReport() {
        logger.info("Requesting quarterly report generation from Data Warehouse...");
        try {
            // "LEGACY_WAIT_PROC" aliases to simulateDataFetch which sleeps
            analyticsTemplate.execute("CALL LEGACY_WAIT_PROC(10000)");
        } catch (Exception e) {
            // Ignore interruption, business error below
        }

        DataWarehouseTimeoutException ex = new DataWarehouseTimeoutException(
                "Data Warehouse Connection Timeout: Report generation exceeded SLA [10s]");
        logger.error("Report generation failed due to timeout", ex);
        throw ex;
    }

    @GetMapping("/marketplace/order/sync")
    @Operation(summary = "Sync Marketplace Order", description = "Synchronizes external marketplace orders via legacy integration bus.")
    public String syncMarketplaceOrder() {
        logger.info("Initiating marketplace order synchronization (Legacy Bus)...");

        // Randomly fail with different exception types to simulate diverse integration
        // issues
        int exceptionType = new java.util.Random().nextInt(6);

        RuntimeException exceptionToThrow;
        switch (exceptionType) {
            case 0:
                exceptionToThrow = new ArithmeticException("Tax calculation error: / by zero in legacy module");
                break;
            case 1:
                exceptionToThrow = new IndexOutOfBoundsException("Order line item index 99 out of bounds (Max: 10)");
                break;
            case 2:
                exceptionToThrow = new IllegalStateException(
                        "Order state mismatch: PENDING cannot transition to ARCHIVED");
                break;
            case 3:
                exceptionToThrow = new IllegalArgumentException("Invalid SKU format detected: 'NULL-SKU'");
                break;
            case 4:
                exceptionToThrow = new UnsupportedOperationException(
                        "Legacy sync protocol v1.2 not supported for region: EU-WEST");
                break;
            default:
                exceptionToThrow = new RuntimeException("Unknown integration error in MarketplaceConnector");
                break;
        }

        logger.error("Marketplace sync failed", exceptionToThrow);
        throw exceptionToThrow;
    }
}
