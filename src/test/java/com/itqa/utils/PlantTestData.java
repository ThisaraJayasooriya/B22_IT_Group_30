package com.itqa.utils;

import com.itqa.config.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public final class PlantTestData {

    private static final Properties localCredentials = loadLocalCredentials();

    private PlantTestData() {}

    private static Properties loadLocalCredentials() {
        Properties props = new Properties();
        try (var stream = PlantTestData.class.getResourceAsStream("/credentials.local.properties")) {
            if (stream != null) {
                props.load(stream);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read credentials.local.properties", e);
        }
        return props;
    }

    public static String resolveCredential(String propKey, String envKey) {
        String sysProp = System.getProperty(propKey);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim();
        }
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String localVal = localCredentials.getProperty(propKey);
        if (localVal != null && !localVal.isBlank()) {
            return localVal.trim();
        }
        return null;
    }

    public static String loginAsClient() {
        String username = resolveCredential("client.username", "CLIENT_USERNAME");
        String password = resolveCredential("client.password", "CLIENT_PASSWORD");
        assertNotNull(username,
                "Missing client username. Set CLIENT_USERNAME env var or client.username in credentials.local.properties");
        assertNotNull(password,
                "Missing client password. Set CLIENT_PASSWORD env var or client.password in credentials.local.properties");

        Response loginResponse = given()
                .baseUri(Config.baseUrl())
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/api/client/public/auth/login");

        assertEquals(200, loginResponse.statusCode(),
                "Client login failed with status " + loginResponse.statusCode());
        assertTrue(loginResponse.jsonPath().getBoolean("success"));
        String token = loginResponse.jsonPath().getString("data.token");
        assertNotNull(token, "Client JWT token should not be null");
        return token;
    }

    public static String loginAsAdminIfConfigured() {
        String username = resolveCredential("admin.username", "ADMIN_USERNAME");
        String password = resolveCredential("admin.password", "ADMIN_PASSWORD");
        if (username == null || password == null) {
            return null;
        }

        Response loginResponse = given()
                .baseUri(Config.baseUrl())
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/api/admin/auth/login");

        assertEquals(200, loginResponse.statusCode(),
                "Admin login failed with status " + loginResponse.statusCode());
        return loginResponse.jsonPath().getString("data.token");
    }

    public static long ensurePlantExistsWithQuantity(String plantName, int expectedQuantity) {
        String adminToken = loginAsAdminIfConfigured();
        if (adminToken != null) {
            Response searchRes = given()
                    .baseUri(Config.baseUrl())
                    .auth().oauth2(adminToken)
                    .queryParam("search", plantName)
                    .queryParam("size", 50)
                    .when()
                    .get("/api/admin/plants");

            assertEquals(200, searchRes.statusCode(), "Failed to query admin plants");
            List<Map<String, Object>> plants = searchRes.jsonPath().getList("data.content");
            for (Map<String, Object> plant : plants) {
                if (plantName.equalsIgnoreCase(String.valueOf(plant.get("name")))) {
                    long id = ((Number) plant.get("id")).longValue();
                    int currentQty = ((Number) plant.get("quantity")).intValue();
                    if (currentQty != expectedQuantity) {
                        Map<String, Object> updateBody = Map.of(
                                "name", plant.get("name"),
                                "categoryId", ((Number) plant.get("categoryId")).longValue(),
                                "price", plant.get("price"),
                                "quantity", expectedQuantity
                        );
                        Response updateRes = given()
                                .baseUri(Config.baseUrl())
                                .auth().oauth2(adminToken)
                                .contentType(ContentType.JSON)
                                .pathParam("id", id)
                                .body(updateBody)
                                .when()
                                .put("/api/admin/plants/{id}");
                        assertEquals(200, updateRes.statusCode(),
                                "Failed to set quantity for plant " + plantName);
                    }
                    return id;
                }
            }
            return fail("Plant not found via Admin API: " + plantName);
        }

        return findPublicPlantIdByName(plantName);
    }

    public static long findPublicPlantIdByName(String plantName) {
        Response searchRes = given()
                .baseUri(Config.baseUrl())
                .queryParam("search", plantName)
                .queryParam("size", 50)
                .when()
                .get("/api/client/public/plants");

        assertEquals(200, searchRes.statusCode(),
                "Failed to query public plant catalog for: " + plantName);
        List<Map<String, Object>> plants = searchRes.jsonPath().getList("data.content");
        for (Map<String, Object> plant : plants) {
            if (plantName.equalsIgnoreCase(String.valueOf(plant.get("name")))) {
                return ((Number) plant.get("id")).longValue();
            }
        }
        return fail("Plant not found in public catalog: " + plantName);
    }
}
