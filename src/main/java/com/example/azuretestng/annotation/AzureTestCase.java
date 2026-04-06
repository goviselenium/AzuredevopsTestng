package com.example.azuretestng.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to map a TestNG test method to an Azure DevOps Test Case ID.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface AzureTestCase {
    /**
     * The Azure DevOps Test Case ID.
     */
    int id();
}