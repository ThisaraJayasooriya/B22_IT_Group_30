package com.itqa.utils;

import com.itqa.api.AuthApi;
import com.itqa.api.CategoryApi;
import com.itqa.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import static io.restassured.RestAssured.given;

/**
 * Per-scenario helper (injected by PicoContainer) for creating dynamic M01 test data
 * and cleaning up ONLY records created during the current scenario.
 */
public final class M01TestDataSupport {
    private final List<Long> createdPlantIds = new ArrayList<>();
    private final List<Long> createdCategoryIds = new ArrayList<>();
    private String adminToken;
    private String clientToken;

    public RequestSpecification baseSpec() {
        return new RequestSpecBuilder().setBaseUri(Config.baseUrl()).build();
    }

    public String adminToken() {
        if (adminToken == null) {
            adminToken = new AuthApi(baseSpec()).adminToken();
        }
        return adminToken;
    }

    public String clientToken() {
        if (clientToken == null) {
            clientToken = new AuthApi(baseSpec()).clientToken();
        }
        return clientToken;
    }

    public RequestSpecification adminSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .addHeader("Authorization", "Bearer " + adminToken())
                .build();
    }

    public RequestSpecification clientSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .addHeader("Authorization", "Bearer " + clientToken())
                .build();
    }

    public CategoryApi categoryApi() {
        return new CategoryApi(adminSpec());
    }

    /** Generates a unique 3..10 character category name starting with prefix (up to 6 chars). */
    public String uniqueCategoryName(String prefix) {
        String clean = prefix.length() > 6 ? prefix.substring(0, 6) : prefix;
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);
        String candidate = clean + suffix;
        return candidate.length() > 10 ? candidate.substring(0, 10) : candidate;
    }

    public void trackCategory(Long id) {
        if (id != null && !createdCategoryIds.contains(id)) {
            createdCategoryIds.add(id);
        }
    }

    public void untrackCategory(Long id) {
        createdCategoryIds.remove(id);
    }

    public Long createMainCategory(String name) {
        Response res = categoryApi().create(name, null);
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to create main category '" + name + "': "
                    + res.statusCode() + " " + res.asString());
        }
        Long id = res.jsonPath().getLong("data.id");
        trackCategory(id);
        return id;
    }

    public Long createSubCategory(String name, long parentId) {
        Response res = categoryApi().create(name, parentId);
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to create sub-category '" + name + "': "
                    + res.statusCode() + " " + res.asString());
        }
        Long id = res.jsonPath().getLong("data.id");
        trackCategory(id);
        return id;
    }

    public Long createPlant(String name, long subCategoryId, double price, int quantity) {
        Response res = given()
                .spec(adminSpec())
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "name", name,
                        "categoryId", subCategoryId,
                        "price", price,
                        "quantity", quantity))
                .when()
                .post("/api/admin/plants");
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to create plant '" + name + "': "
                    + res.statusCode() + " " + res.asString());
        }
        Long id = res.jsonPath().getLong("data.id");
        createdPlantIds.add(id);
        return id;
    }

    public void recordAdminSale(long plantId, int quantity) {
        Response res = given()
                .spec(adminSpec())
                .contentType(ContentType.JSON)
                .body(Map.of("plantId", plantId, "quantity", quantity))
                .when()
                .post("/api/admin/sales");
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to record admin sale: "
                    + res.statusCode() + " " + res.asString());
        }
    }

    public void recordClientPurchase(long plantId, int quantity) {
        Response res = given()
                .spec(clientSpec())
                .contentType(ContentType.JSON)
                .body(Map.of("plantId", plantId, "quantity", quantity))
                .when()
                .post("/api/client/purchases");
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to record client purchase: "
                    + res.statusCode() + " " + res.asString());
        }
    }

    public Long findCategoryIdByExactName(String name) {
        Response res = categoryApi().list(Map.of("search", name, "page", 1, "size", 100));
        if (res.statusCode() != 200) return null;
        List<Map<String, Object>> items = res.jsonPath().getList("data.content");
        if (items == null) return null;
        for (Map<String, Object> item : items) {
            if (name.equalsIgnoreCase(String.valueOf(item.get("name")))) {
                return ((Number) item.get("id")).longValue();
            }
        }
        return null;
    }

    /** Deletes tracked plants first, then tracked categories in reverse order (sub-categories before main). */
    public void cleanup() {
        List<Long> plants = new ArrayList<>(createdPlantIds);
        Collections.reverse(plants);
        for (Long plantId : plants) {
            try {
                given().spec(adminSpec()).when().delete("/api/admin/plants/{id}", plantId);
            } catch (RuntimeException ignored) {
                // Best-effort cleanup (plants with sales cannot be deleted)
            }
        }
        createdPlantIds.clear();

        List<Long> categories = new ArrayList<>(createdCategoryIds);
        Collections.reverse(categories);
        for (Long categoryId : categories) {
            try {
                categoryApi().delete(categoryId);
            } catch (RuntimeException ignored) {
                // Best-effort cleanup
            }
        }
        createdCategoryIds.clear();
    }
}
