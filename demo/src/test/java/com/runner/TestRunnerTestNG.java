package com.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/Features",
        glue = {"com.setup", "com.stepDefinitionTestNG"},
        plugin = {"pretty", "html:target/Reports/CucumberReport.html",
                "json:target/Reports/Json/cucumber.json",
                "junit:target/Reports/JUnit/cucumber.xml",
                "rerun:target/Reports/rerun.txt",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"},
        monochrome = true)
public class TestRunnerTestNG extends AbstractTestNGCucumberTests {
}
