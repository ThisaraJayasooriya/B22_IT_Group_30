package com.itqa.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;

/** Client purchase endpoints. The specification must already carry a client token. */
public record PurchasesApi(RequestSpecification spec) {
    public Response create(long plantId, int quantity) {
        return given().spec(spec).contentType(ContentType.JSON)
                .body(Map.of("plantId", plantId, "quantity", quantity))
                .when().post("/api/client/purchases");
    }

    public Response list(Map<String, ?> query) {
        return given().spec(spec).queryParams(query).when().get("/api/client/purchases");
    }
}
