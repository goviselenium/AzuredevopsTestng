package com.example.azuretestng.model;

/**
 * Model for creating a Test Run in Azure DevOps.
 */
public class TestRunRequest {
    private String name;
    private boolean automated = true;
    private String state = "InProgress";

    public TestRunRequest(String name) {
        this.name = name;
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isAutomated() {
        return automated;
    }

    public void setAutomated(boolean automated) {
        this.automated = automated;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}