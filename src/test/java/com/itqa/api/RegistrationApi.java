package com.itqa.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

import static io.restassured.RestAssured.given;

public record RegistrationApi(RequestSpecification spec) {
    public Response register(Map<String, Object> payload) {
        return given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/client/public/auth/register");
    }
}
