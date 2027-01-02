package com.itqa.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.Map;
import static io.restassured.RestAssured.given;

public record CategoryApi(RequestSpecification spec) {

    public Response create(String name, Long parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/admin/categories");
    }

    public Response update(long id, String name, Long parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/admin/categories/{id}", id);
    }

    public Response delete(long id) {
        return given()
                .spec(spec)
                .when()
                .delete("/api/admin/categories/{id}", id);
    }

    public Response getById(long id) {
        return given()
                .spec(spec)
                .when()
                .get("/api/admin/categories/{id}", id);
    }

    public Response list(Map<String, ?> queryParams) {
        return given()
                .spec(spec)
                .queryParams(queryParams)
                .when()
                .get("/api/admin/categories");
    }

    public Response listMain() {
        return given()
                .spec(spec)
                .when()
                .get("/api/admin/categories/main");
    }
}
