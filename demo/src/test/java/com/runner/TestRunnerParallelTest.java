package com.runner;

import org.testng.annotations.DataProvider;

public final class TestRunnerParallelTest extends TestRunnerTestNG {
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
