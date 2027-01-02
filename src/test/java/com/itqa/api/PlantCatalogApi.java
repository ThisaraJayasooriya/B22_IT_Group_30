package com.itqa.api;

import com.itqa.config.Config;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class PlantCatalogApi {

    public Response getPlants(Map<String, Object> params) {
        return given()
                .baseUri(Config.baseUrl())
                .queryParams(params)
                .when()
                .get("/api/client/public/plants");
    }

    public Response getCategories() {
        return given()
                .baseUri(Config.baseUrl())
                .when()
                .get("/api/client/public/categories");
    }
}