package com.itqa.api;

import com.itqa.config.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class ClientPurchasesApi {

    public Response getPurchases(String clientToken) {
        return getPurchases(clientToken, Map.of());
    }

    public Response getPurchases(String clientToken, Map<String, Object> queryParams) {
        return given()
                .baseUri(Config.baseUrl())
                .auth().oauth2(clientToken)
                .queryParams(queryParams)
                .when()
                .get("/api/client/purchases");
    }

    public Response createPurchase(String clientToken, long plantId, int quantity) {
        return given()
                .baseUri(Config.baseUrl())
                .auth().oauth2(clientToken)
                .contentType(ContentType.JSON)
                .body(Map.of("plantId", plantId, "quantity", quantity))
                .when()
                .post("/api/client/purchases");
    }
}
