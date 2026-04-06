package com.example.azuretestng.config;

/**
 * Configuration class for Azure DevOps settings.
 * Reads values from Maven system properties.
 */
public class AzureConfig {

    private static final String ORG_PROPERTY = "azure.org";
    private static final String PROJECT_PROPERTY = "azure.project";
    private static final String PAT_PROPERTY = "azure.pat";

    private final String organization;
    private final String project;
    private final String personalAccessToken;

    public AzureConfig() {
        this.organization = System.getProperty(ORG_PROPERTY);
        this.project = System.getProperty(PROJECT_PROPERTY);
        this.personalAccessToken = System.getProperty(PAT_PROPERTY);

        if (organization == null || organization.isEmpty()) {
            throw new IllegalArgumentException("Azure organization not set. Use -D" + ORG_PROPERTY);
        }
        if (project == null || project.isEmpty()) {
            throw new IllegalArgumentException("Azure project not set. Use -D" + PROJECT_PROPERTY);
        }
        if (personalAccessToken == null || personalAccessToken.isEmpty()) {
            throw new IllegalArgumentException("Azure PAT not set. Use -D" + PAT_PROPERTY);
        }
    }

    public String getOrganization() {
        return organization;
    }

    public String getProject() {
        return project;
    }

    public String getPersonalAccessToken() {
        return personalAccessToken;
    }

    public String getBaseUrl() {
        return "https://dev.azure.com/" + organization + "/" + project;
    }
}