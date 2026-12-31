package com.itqa.tests.api;

import com.itqa.api.HealthApi;
import com.itqa.base.BaseApiTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import static org.hamcrest.Matchers.equalTo;

class HealthApiTest extends BaseApiTest {
    @ParameterizedTest(name = "Health field {0} should be {1}")
    @CsvFileSource(resources = "/data/health.csv", numLinesToSkip = 1)
    void serviceIsReady(String field, String expected) {
        new HealthApi(request()).check().then().statusCode(200)
                .body("success", equalTo(true))
                .body("data." + field, equalTo(expected));
    }
}
