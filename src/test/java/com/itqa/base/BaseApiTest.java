package com.itqa.base;

import com.itqa.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

public abstract class BaseApiTest {
    protected RequestSpecification request() {
        return new RequestSpecBuilder().setBaseUri(Config.baseUrl()).build();
    }

    protected RequestSpecification authenticatedRequest(String token) {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }
}
