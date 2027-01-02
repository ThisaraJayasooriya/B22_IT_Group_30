package com.itqa.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;

/** Admin plant endpoints, plus the category lists that feed the plant form and filter. */
public record PlantApi(RequestSpecification spec) {
    private static final String PLANTS = "/api/admin/plants";
    private static final String PLANT = PLANTS + "/{id}";

    public Response list(Map<String, ?> queryParams) {
        return given().spec(spec).queryParams(queryParams).when().get(PLANTS);
    }

    public Response getById(long id) {
        return given().spec(spec).when().get(PLANT, id);
    }

    public Response create(Map<String, ?> body) {
        return given().spec(spec).contentType(ContentType.JSON).body(body).when().post(PLANTS);
    }

    public Response update(long id, Map<String, ?> body) {
        return given().spec(spec).contentType(ContentType.JSON).body(body).when().put(PLANT, id);
    }

    public Response delete(long id) {
        return given().spec(spec).when().delete(PLANT, id);
    }

    public Response subCategories() {
        return given().spec(spec).when().get("/api/admin/categories/sub");
    }

    public Response mainCategories() {
        return given().spec(spec).when().get("/api/admin/categories/main");
    }
}
