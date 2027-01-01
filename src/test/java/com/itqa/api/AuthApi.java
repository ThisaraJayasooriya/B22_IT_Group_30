package com.itqa.api;

import com.itqa.config.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;

public record AuthApi(RequestSpecification spec) {
    public Response loginAdmin(String username, String password) {
        return given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/api/admin/auth/login");
    }

    public Response loginClient(String username, String password) {
        return given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/api/client/public/auth/login");
    }

    public String adminToken() {
        Response response = loginAdmin(Config.adminUsername(), Config.adminPassword());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Admin API login failed with HTTP " + response.statusCode()
                    + ": " + response.asString());
        }
        return response.jsonPath().getString("data.token");
    }

    public String clientToken() {
        Response response = loginClient(Config.clientUsername(), Config.clientPassword());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Client API login failed with HTTP " + response.statusCode()
                    + ": " + response.asString());
        }
        return response.jsonPath().getString("data.token");
    }

    public Response logoutAdmin(String token) {
        return given()
                .spec(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .post("/api/admin/auth/logout");
    }

    public Response logoutClient(String token) {
        return given()
                .spec(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .post("/api/client/auth/logout");
    }
}
