package com.example.azuretestng.model;

/**
 * Model for a Test Result in Azure DevOps.
 */
public class TestResult {
    private TestCase testCase;
    private String outcome;
    private String state = "Completed";
    private String errorMessage;
    private String stackTrace;

    public TestResult(int testCaseId, String outcome) {
        this.testCase = new TestCase(testCaseId);
        this.outcome = outcome;
    }

    // Getters and setters
    public TestCase getTestCase() {
        return testCase;
    }

    public void setTestCase(TestCase testCase) {
        this.testCase = testCase;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }

    public static class TestCase {
        private int id;

        public TestCase(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }
    }
}