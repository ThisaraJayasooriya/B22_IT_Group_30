package com.itqa.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;

/** Admin sales endpoints. The specification must already carry an admin token. */
public record SalesApi(RequestSpecification spec) {
    public Response create(Map<String, Object> body) {
        return given().spec(spec).contentType(ContentType.JSON).body(body).when().post("/api/admin/sales");
    }

    public Response list(Map<String, ?> query) {
        return given().spec(spec).queryParams(query).when().get("/api/admin/sales");
    }

    public Response delete(long id) {
        return given().spec(spec).when().delete("/api/admin/sales/{id}", id);
    }
}
