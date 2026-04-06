package com.example.azuretestng.client;

import com.example.azuretestng.config.AzureConfig;
import com.example.azuretestng.model.TestResult;
import com.example.azuretestng.model.TestRunRequest;
import com.example.azuretestng.model.TestRunResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

/**
 * Client for interacting with Azure DevOps REST APIs.
 */
public class AzureDevOpsClient {

    private static final Logger logger = LoggerFactory.getLogger(AzureDevOpsClient.class);
    private static final String API_VERSION = "6.0";

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final AzureConfig config;
    private final String authHeader;

    public AzureDevOpsClient(AzureConfig config) {
        this.config = config;
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
        this.authHeader = "Basic " + Base64.getEncoder().encodeToString((":" + config.getPersonalAccessToken()).getBytes());
    }

    /**
     * Creates a new Test Run.
     */
    public TestRunResponse createTestRun(String runName) throws IOException {
        String url = config.getBaseUrl() + "/_apis/test/runs?api-version=" + API_VERSION;
        TestRunRequest requestBody = new TestRunRequest(runName);

        String json = objectMapper.writeValueAsString(requestBody);
        RequestBody body = RequestBody.create(json, MediaType.get("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Authorization", authHeader)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to create test run: " + response.code() + " " + response.message());
            }
            String responseBody = response.body().string();
            return objectMapper.readValue(responseBody, TestRunResponse.class);
        }
    }

    /**
     * Adds test results to a Test Run.
     */
    public void addTestResults(int runId, List<TestResult> results) throws IOException {
        String url = config.getBaseUrl() + "/_apis/test/runs/" + runId + "/results?api-version=" + API_VERSION;

        String json = objectMapper.writeValueAsString(results);
        RequestBody body = RequestBody.create(json, MediaType.get("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Authorization", authHeader)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to add test results: " + response.code() + " " + response.message());
            }
            logger.info("Added {} test results to run {}", results.size(), runId);
        }
    }

    /**
     * Completes a Test Run.
     */
    public void completeTestRun(int runId) throws IOException {
        String url = config.getBaseUrl() + "/_apis/test/runs/" + runId + "?api-version=" + API_VERSION;

        String json = "{\"state\": \"Completed\"}";
        RequestBody body = RequestBody.create(json, MediaType.get("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .patch(body)
                .addHeader("Authorization", authHeader)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to complete test run: " + response.code() + " " + response.message());
            }
            logger.info("Completed test run {}", runId);
        }
    }
}