package com.example;

import com.example.azuretestng.annotation.AzureTestCase;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SampleTest {

    private WebDriver driver;

    @BeforeMethod
    public void setUp() {
        // Set up WebDriver (assuming ChromeDriver is in PATH)
        driver = new ChromeDriver();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @AzureTestCase(id = 12345)
    public void testGoogleSearch() {
        driver.get("https://www.google.com");
        Assert.assertEquals(driver.getTitle(), "Google", "Title should be Google");
    }

    @Test
    @AzureTestCase(id = 12346)
    public void testFailingTest() {
        driver.get("https://www.google.com");
        Assert.fail("This test is designed to fail");
    }

    @Test
    @AzureTestCase(id = 12347)
    public void testSkippedTest() {
        throw new org.testng.SkipException("Skipping this test");
    }
}