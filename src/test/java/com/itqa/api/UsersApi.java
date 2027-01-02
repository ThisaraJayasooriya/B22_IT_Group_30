package com.itqa.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;

public record UsersApi(RequestSpecification spec) {

    public Response listUsers(Map<String, ?> queryParams) {
        var req = given().spec(spec);
        if (queryParams != null && !queryParams.isEmpty()) {
            req = req.queryParams(queryParams);
        }
        return req.when().get("/api/admin/users");
    }

    public Response listUsers() {
        return listUsers(Map.of());
    }

    public Response listUsersWithToken(String token, Map<String, ?> queryParams) {
        var req = given().spec(spec).header("Authorization", "Bearer " + token);
        if (queryParams != null && !queryParams.isEmpty()) {
            req = req.queryParams(queryParams);
        }
        return req.when().get("/api/admin/users");
    }

    public Response activate(long userId) {
        return given().spec(spec).when().patch("/api/admin/users/{id}/activate", userId);
    }

    public Response activateWithToken(String token, long userId) {
        return given().spec(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .patch("/api/admin/users/{id}/activate", userId);
    }

    public Response deactivate(long userId) {
        return given().spec(spec).when().patch("/api/admin/users/{id}/deactivate", userId);
    }

    public Response deactivateWithToken(String token, long userId) {
        return given().spec(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .patch("/api/admin/users/{id}/deactivate", userId);
    }

    public Response getClientMe() {
        return given().spec(spec).when().get("/api/client/me");
    }

    public Response getClientMeWithToken(String token) {
        return given().spec(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/client/me");
    }
}
