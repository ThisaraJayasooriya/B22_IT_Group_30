package com.itqa.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public record BuyPlantApi(RequestSpecification spec) {

    public Response getBuyInfo(String clientToken, long plantId) {
        return given()
                .spec(spec)
                .header("Authorization", "Bearer " + clientToken)
                .when()
                .get("/api/client/plants/{id}/buy-info", plantId);
    }

    public Response createPurchase(String clientToken, Map<String, Object> payload) {
        return given()
                .spec(spec)
                .header("Authorization", "Bearer " + clientToken)
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/client/purchases");
    }

    public Response getAdminSales(String adminToken, String search) {
        var req = given()
                .spec(spec)
                .header("Authorization", "Bearer " + adminToken)
                .queryParam("page", 1)
                .queryParam("size", 50);
        if (search != null && !search.isBlank()) {
            req.queryParam("search", search);
        }
        return req.when().get("/api/admin/sales");
    }

    public Response createAdminSale(String adminToken, long plantId, int quantity) {
        return given()
                .spec(spec)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(Map.of("plantId", plantId, "quantity", quantity))
                .when()
                .post("/api/admin/sales");
    }

    public long ensureSubCategoryId(String adminToken) {
        Response subResp = given()
                .spec(spec)
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/api/admin/categories/sub");
        if (subResp.statusCode() == 200) {
            List<Map<String, Object>> subs = subResp.jsonPath().getList("data");
            if (subs != null && !subs.isEmpty()) {
                return ((Number) subs.get(0).get("id")).longValue();
            }
        }

        long mainId;
        Response mainListResp = given()
                .spec(spec)
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/api/admin/categories/main");
        List<Map<String, Object>> mains = mainListResp.statusCode() == 200
                ? mainListResp.jsonPath().getList("data") : List.of();
        if (mains != null && !mains.isEmpty()) {
            mainId = ((Number) mains.get(0).get("id")).longValue();
        } else {
            String mainName = "M6M" + (System.currentTimeMillis() % 100000L);
            Response createMain = given()
                    .spec(spec)
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(ContentType.JSON)
                    .body(Map.of("name", mainName))
                    .when()
                    .post("/api/admin/categories");
            if (createMain.statusCode() != 201) {
                throw new IllegalStateException("Failed to create main category: " + createMain.asString());
            }
            mainId = createMain.jsonPath().getLong("data.id");
        }

        String subName = "M6S" + (System.currentTimeMillis() % 100000L);
        Map<String, Object> subBody = new HashMap<>();
        subBody.put("name", subName);
        subBody.put("parentId", mainId);
        Response createSub = given()
                .spec(spec)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(subBody)
                .when()
                .post("/api/admin/categories");
        if (createSub.statusCode() != 201) {
            throw new IllegalStateException("Failed to create sub-category: " + createSub.asString());
        }
        return createSub.jsonPath().getLong("data.id");
    }

    public long createPlantFixture(String adminToken, String name, double price, int quantity) {
        long subCategoryId = ensureSubCategoryId(adminToken);
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("categoryId", subCategoryId);
        body.put("price", price);
        body.put("quantity", quantity);

        Response resp = given()
                .spec(spec)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/admin/plants");
        if (resp.statusCode() != 201) {
            throw new IllegalStateException("Failed to create plant fixture (" + resp.statusCode() + "): " + resp.asString());
        }
        return resp.jsonPath().getLong("data.id");
    }
}
