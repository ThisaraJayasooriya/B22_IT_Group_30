package com.itqa.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;

/** Plant, category and account calls needed only to prepare and verify sales and purchase data. */
public record SalesSupportApi(RequestSpecification spec) {
    public Response subCategories() {
        return given().spec(spec).when().get("/api/admin/categories/sub");
    }

    public Response createPlant(Map<String, Object> body) {
        return given().spec(spec).contentType(ContentType.JSON).body(body).when().post("/api/admin/plants");
    }

    public Response plant(long id) {
        return given().spec(spec).when().get("/api/admin/plants/{id}", id);
    }

    public Response updatePlant(long id, Map<String, Object> body) {
        return given().spec(spec).contentType(ContentType.JSON).body(body).when().put("/api/admin/plants/{id}", id);
    }

    public Response deletePlant(long id) {
        return given().spec(spec).when().delete("/api/admin/plants/{id}", id);
    }

    public Response inStockPlants() {
        return given().spec(spec).when().get("/api/admin/plants/in-stock");
    }

    public Response catalogPlant(long id) {
        return given().spec(spec).when().get("/api/client/public/plants/{id}", id);
    }

    /**
     * Registers the way the web page does. The header identifies a web request: accounts registered without it
     * cannot log in (BUG-M6-002, covered by Member 6), which would block unrelated purchase checks.
     */
    public Response registerFromWeb(Map<String, Object> body) {
        return given().spec(spec).header("X-Requested-With", "XMLHttpRequest")
                .contentType(ContentType.JSON).body(body)
                .when().post("/api/client/public/auth/register");
    }

    public Response deactivateUser(long id) {
        return given().spec(spec).when().patch("/api/admin/users/{id}/deactivate", id);
    }
}
