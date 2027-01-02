package com.itqa.api;

import com.itqa.config.Config;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class PlantDetailsApi {

    public Response getPlantById(long plantId) {

        return given()
                .baseUri(Config.baseUrl())
                .pathParam("id", plantId)
                .when()
                .get("/api/client/public/plants/{id}");
    }

    public Response getPlantByIdAsClient(
            long plantId, String token) {

        return given()
                .baseUri(Config.baseUrl())
                .auth().oauth2(token)
                .pathParam("id", plantId)
                .when()
                .get("/api/client/public/plants/{id}");
    }
}