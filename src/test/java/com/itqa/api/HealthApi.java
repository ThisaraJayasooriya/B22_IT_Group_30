package com.itqa.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import static io.restassured.RestAssured.given;

public record HealthApi(RequestSpecification spec) {
    public Response check() {
        return given().spec(spec).when().get("/api/health");
    }
}
