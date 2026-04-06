package com.example.azuretestng.utils;

import com.example.azuretestng.client.AzureDevOpsClient;
import com.example.azuretestng.model.TestResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Utility for batching test results to improve performance.
 */
public class BatchProcessor {

    private static final Logger logger = LoggerFactory.getLogger(BatchProcessor.class);

    private final AzureDevOpsClient client;
    private final int runId;
    private final int batchSize;
    private final long flushIntervalMs;
    private final List<TestResult> batch = new ArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public BatchProcessor(AzureDevOpsClient client, int runId, int batchSize, long flushIntervalMs) {
        this.client = client;
        this.runId = runId;
        this.batchSize = batchSize;
        this.flushIntervalMs = flushIntervalMs;

        // Schedule periodic flush
        scheduler.scheduleAtFixedRate(this::flush, flushIntervalMs, flushIntervalMs, TimeUnit.MILLISECONDS);
    }

    public synchronized void addResult(TestResult result) {
        batch.add(result);
        if (batch.size() >= batchSize) {
            flush();
        }
    }

    public synchronized void flush() {
        if (batch.isEmpty()) {
            return;
        }
        List<TestResult> toSend = new ArrayList<>(batch);
        batch.clear();

        try {
            client.addTestResults(runId, toSend);
        } catch (IOException e) {
            logger.error("Failed to send batch of test results", e);
            // In production, might want to retry or store for later
        }
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
        flush(); // Final flush
    }
}