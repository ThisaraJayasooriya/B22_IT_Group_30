package com.itqa.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import static io.restassured.RestAssured.given;

public record DashboardApi(RequestSpecification spec) {
    public Response summary() {
        return given()
                .spec(spec)
                .when()
                .get("/api/admin/dashboard/summary");
    }
}
