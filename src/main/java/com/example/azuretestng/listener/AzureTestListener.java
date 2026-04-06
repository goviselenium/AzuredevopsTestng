package com.example.azuretestng.listener;

import com.example.azuretestng.annotation.AzureTestCase;
import com.example.azuretestng.client.AzureDevOpsClient;
import com.example.azuretestng.config.AzureConfig;
import com.example.azuretestng.model.TestResult;
import com.example.azuretestng.model.TestRunResponse;
import com.example.azuretestng.utils.BatchProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.*;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * TestNG listener that integrates with Azure DevOps Test Plans.
 */
public class AzureTestListener implements ITestListener {

    private static final Logger logger = LoggerFactory.getLogger(AzureTestListener.class);

    private AzureDevOpsClient client;
    private BatchProcessor batchProcessor;
    private int runId;
    private final AtomicInteger testCount = new AtomicInteger(0);

    @Override
    public void onStart(ITestContext context) {
        try {
            AzureConfig config = new AzureConfig();
            client = new AzureDevOpsClient(config);
            TestRunResponse runResponse = client.createTestRun("TestNG Run - " + context.getName());
            runId = runResponse.getId();
            batchProcessor = new BatchProcessor(client, runId, 10, 30000); // Batch of 10 or every 30s
            logger.info("Started Azure Test Run: {}", runId);
        } catch (Exception e) {
            logger.error("Failed to initialize Azure integration", e);
            // Continue without Azure integration
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        processResult(result, "Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        processResult(result, "Failed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        processResult(result, "NotExecuted");
    }

    private void processResult(ITestResult result, String outcome) {
        if (client == null || batchProcessor == null) {
            return;
        }

        try {
            int testCaseId = getTestCaseId(result);
            if (testCaseId == -1) {
                logger.warn("No @AzureTestCase annotation found for test: {}", result.getMethod().getMethodName());
                return;
            }

            TestResult testResult = new TestResult(testCaseId, outcome);
            if (outcome.equals("Failed")) {
                testResult.setErrorMessage(result.getThrowable().getMessage());
                testResult.setStackTrace(getStackTrace(result.getThrowable()));
            }

            batchProcessor.addResult(testResult);
            testCount.incrementAndGet();
        } catch (Exception e) {
            logger.error("Failed to process test result", e);
        }
    }

    private int getTestCaseId(ITestResult result) {
        Method method = result.getMethod().getConstructorOrMethod().getMethod();
        AzureTestCase annotation = method.getAnnotation(AzureTestCase.class);
        return annotation != null ? annotation.id() : -1;
    }

    private String getStackTrace(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : throwable.getStackTrace()) {
            sb.append(element.toString()).append("\n");
        }
        return sb.toString();
    }

    @Override
    public void onFinish(ITestContext context) {
        if (batchProcessor != null) {
            batchProcessor.shutdown();
        }
        if (client != null && runId > 0) {
            try {
                client.completeTestRun(runId);
                logger.info("Completed Azure Test Run: {} with {} tests", runId, testCount.get());
            } catch (Exception e) {
                logger.error("Failed to complete test run", e);
            }
        }
    }

    // Other ITestListener methods can be left empty or add logging if needed
    @Override
    public void onTestStart(ITestResult result) {}

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {}
}