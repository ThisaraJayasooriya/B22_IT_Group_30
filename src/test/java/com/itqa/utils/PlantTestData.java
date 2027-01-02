package com.itqa.utils;

import com.itqa.api.ClientPurchasesApi;
import com.itqa.config.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public final class PlantTestData {

    public record ControlledClient(
            String alias,
            String username,
            String password,
            String token
    ) {}

    public record PurchaseIsolationData(
            Map<String, ControlledClient> clients,
            Map<String, Set<Long>> expectedPurchaseIdsByAlias,
            Set<Long> adminSaleIds
    ) {
        public ControlledClient client(String alias) {
            ControlledClient c = clients.get(alias);
            assertNotNull(c, "Unknown controlled client alias: " + alias);
            return c;
        }

        public Set<Long> expectedPurchaseIdsFor(String alias) {
            return expectedPurchaseIdsByAlias.getOrDefault(alias, Set.of());
        }
    }

    private static final Properties localCredentials = loadLocalCredentials();
    private static PurchaseIsolationData cachedIsolationData;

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
        return loginClientAccount(username, password);
    }

    public static String loginClientAccount(String username, String password) {
        Response loginResponse = given()
                .baseUri(Config.baseUrl())
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/api/client/public/auth/login");

        assertEquals(200, loginResponse.statusCode(),
                "Client login failed for " + username + " with status " + loginResponse.statusCode());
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
            Map<String, Object> plant = findAdminPlantByName(adminToken, plantName);
            long id = ((Number) plant.get("id")).longValue();
            int currentQty = ((Number) plant.get("quantity")).intValue();
            if (currentQty != expectedQuantity) {
                updateAdminPlantQuantity(adminToken, plant, expectedQuantity);
            }
            return id;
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

    public static synchronized PurchaseIsolationData preparePurchaseIsolationData() {
        if (cachedIsolationData != null) {
            // Refresh fresh tokens for the cached controlled accounts
            Map<String, ControlledClient> refreshedClients = new LinkedHashMap<>();
            for (var entry : cachedIsolationData.clients().entrySet()) {
                ControlledClient c = entry.getValue();
                String freshToken = loginClientAccount(c.username(), c.password());
                refreshedClients.put(entry.getKey(),
                        new ControlledClient(c.alias(), c.username(), c.password(), freshToken));
            }
            cachedIsolationData = new PurchaseIsolationData(
                    Collections.unmodifiableMap(refreshedClients),
                    cachedIsolationData.expectedPurchaseIdsByAlias(),
                    cachedIsolationData.adminSaleIds()
            );
            return cachedIsolationData;
        }

        String adminToken = loginAsAdminIfConfigured();
        assertNotNull(adminToken,
                "Admin credentials are required to prepare and restore purchase isolation test data");

        String sharedPassword = resolveCredential("client.isolation.password", "CLIENT_ISOLATION_PASSWORD");
        if (sharedPassword == null) {
            sharedPassword = resolveCredential("client.password", "CLIENT_PASSWORD");
        }
        assertNotNull(sharedPassword,
                "Missing client password for controlled test accounts. Set CLIENT_PASSWORD or credentials.local.properties");

        ControlledClient clientA = ensureControlledClient(
                "ClientA", "m05_client_a", "Client A Test", "m05_client_a@qatraining.local", sharedPassword);
        ControlledClient clientB = ensureControlledClient(
                "ClientB", "m05_client_b", "Client B Test", "m05_client_b@qatraining.local", sharedPassword);
        ControlledClient clientC = ensureControlledClient(
                "ClientC", "m05_client_c", "Client C Test", "m05_client_c@qatraining.local", sharedPassword);

        List<Map<String, Object>> existingSales = fetchAllAdminSales(adminToken);

        Set<Long> clientAIssuedIds = filterSaleIdsByCustomer(existingSales, clientA.username());
        if (clientAIssuedIds.isEmpty()) {
            long purchaseId = createClientPurchaseRestoringStock(adminToken, clientA.token(), "Mint", 1);
            clientAIssuedIds.add(purchaseId);
        }

        Set<Long> clientBIssuedIds = filterSaleIdsByCustomer(existingSales, clientB.username());
        if (clientBIssuedIds.isEmpty()) {
            long purchaseId = createClientPurchaseRestoringStock(adminToken, clientB.token(), "Hibiscus", 1);
            clientBIssuedIds.add(purchaseId);
        }

        Set<Long> adminIssuedIds = filterAdminSaleIds(existingSales);
        if (adminIssuedIds.isEmpty()) {
            long saleId = createAdminSaleRestoringStock(adminToken, "Rosemary", 1);
            adminIssuedIds.add(saleId);
        }

        // Re-read authoritative ground truth from Admin Sales ledger
        List<Map<String, Object>> groundTruthSales = fetchAllAdminSales(adminToken);
        Map<String, Set<Long>> expectedIds = new LinkedHashMap<>();
        expectedIds.put("ClientA", Collections.unmodifiableSet(
                filterSaleIdsByCustomer(groundTruthSales, clientA.username())));
        expectedIds.put("ClientB", Collections.unmodifiableSet(
                filterSaleIdsByCustomer(groundTruthSales, clientB.username())));
        expectedIds.put("ClientC", Collections.unmodifiableSet(
                filterSaleIdsByCustomer(groundTruthSales, clientC.username())));

        assertEquals(1, expectedIds.get("ClientA").size(),
                "Controlled ClientA should have exactly 1 prepared purchase in database");
        assertEquals(1, expectedIds.get("ClientB").size(),
                "Controlled ClientB should have exactly 1 prepared purchase in database");
        assertEquals(0, expectedIds.get("ClientC").size(),
                "Controlled ClientC should have 0 purchases in database");

        Set<Long> finalAdminSaleIds = Collections.unmodifiableSet(filterAdminSaleIds(groundTruthSales));
        assertFalse(finalAdminSaleIds.isEmpty(), "Expected at least 1 Admin sale in database");

        Map<String, ControlledClient> clientMap = new LinkedHashMap<>();
        clientMap.put("ClientA", clientA);
        clientMap.put("ClientB", clientB);
        clientMap.put("ClientC", clientC);

        cachedIsolationData = new PurchaseIsolationData(
                Collections.unmodifiableMap(clientMap),
                Collections.unmodifiableMap(expectedIds),
                finalAdminSaleIds
        );
        return cachedIsolationData;
    }

    private static ControlledClient ensureControlledClient(
            String alias,
            String defaultUsername,
            String fullName,
            String email,
            String password
    ) {
        String envKey = "CLIENT_" + alias.substring(alias.length() - 1).toUpperCase() + "_USERNAME";
        String propKey = "client." + alias.substring(alias.length() - 1).toLowerCase() + ".username";
        String configuredUsername = resolveCredential(propKey, envKey);
        final String username = configuredUsername != null ? configuredUsername : defaultUsername;

        Response loginAttempt = given()
                .baseUri(Config.baseUrl())
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/api/client/public/auth/login");

        if (loginAttempt.statusCode() == 401 || loginAttempt.statusCode() == 404) {
            Response regResponse = given()
                    .baseUri(Config.baseUrl())
                    .header("X-Requested-With", "XMLHttpRequest")
                    .contentType(ContentType.JSON)
                    .body(Map.of(
                            "fullName", fullName,
                            "email", email,
                            "username", username,
                            "password", password,
                            "confirmPassword", password
                    ))
                    .when()
                    .post("/api/client/public/auth/register");

            assertTrue(
                    regResponse.statusCode() == 201 || regResponse.statusCode() == 200,
                    () -> "Failed to register controlled client " + username
                            + " (status " + regResponse.statusCode() + ": " + regResponse.asString() + ")"
            );
            String token = loginClientAccount(username, password);
            return new ControlledClient(alias, username, password, token);
        }

        assertEquals(200, loginAttempt.statusCode(),
                "Unexpected login status for controlled client " + username + ": " + loginAttempt.asString());
        String token = loginAttempt.jsonPath().getString("data.token");
        return new ControlledClient(alias, username, password, token);
    }

    private static long createClientPurchaseRestoringStock(
            String adminToken,
            String clientToken,
            String plantName,
            int buyQty
    ) {
        Map<String, Object> plantBefore = findAdminPlantByName(adminToken, plantName);
        long plantId = ((Number) plantBefore.get("id")).longValue();
        int originalQty = ((Number) plantBefore.get("quantity")).intValue();
        if (originalQty < buyQty) {
            updateAdminPlantQuantity(adminToken, plantBefore, buyQty + 5);
        }

        try {
            Response purchaseRes = new ClientPurchasesApi().createPurchase(clientToken, plantId, buyQty);
            assertEquals(201, purchaseRes.statusCode(),
                    "Failed to create controlled client purchase for " + plantName + ": " + purchaseRes.asString());
            return purchaseRes.jsonPath().getLong("data.id");
        } finally {
            updateAdminPlantQuantity(adminToken, plantBefore, originalQty);
        }
    }

    private static long createAdminSaleRestoringStock(
            String adminToken,
            String plantName,
            int sellQty
    ) {
        Map<String, Object> plantBefore = findAdminPlantByName(adminToken, plantName);
        long plantId = ((Number) plantBefore.get("id")).longValue();
        int originalQty = ((Number) plantBefore.get("quantity")).intValue();
        if (originalQty < sellQty) {
            updateAdminPlantQuantity(adminToken, plantBefore, sellQty + 5);
        }

        try {
            Response saleRes = given()
                    .baseUri(Config.baseUrl())
                    .auth().oauth2(adminToken)
                    .contentType(ContentType.JSON)
                    .body(Map.of("plantId", plantId, "quantity", sellQty))
                    .when()
                    .post("/api/admin/sales");
            assertEquals(201, saleRes.statusCode(),
                    "Failed to create controlled admin sale for " + plantName + ": " + saleRes.asString());
            return saleRes.jsonPath().getLong("data.id");
        } finally {
            updateAdminPlantQuantity(adminToken, plantBefore, originalQty);
        }
    }

    private static List<Map<String, Object>> fetchAllAdminSales(String adminToken) {
        Response salesRes = given()
                .baseUri(Config.baseUrl())
                .auth().oauth2(adminToken)
                .queryParam("size", 100)
                .when()
                .get("/api/admin/sales");
        assertEquals(200, salesRes.statusCode(), "Failed to fetch admin sales ledger");
        return salesRes.jsonPath().getList("data.content");
    }

    private static Set<Long> filterSaleIdsByCustomer(List<Map<String, Object>> sales, String username) {
        Set<Long> ids = new LinkedHashSet<>();
        for (Map<String, Object> sale : sales) {
            if ("CLIENT".equals(String.valueOf(sale.get("customerType")))
                    && username.equalsIgnoreCase(String.valueOf(sale.get("customer")))) {
                ids.add(((Number) sale.get("id")).longValue());
            }
        }
        return ids;
    }

    private static Set<Long> filterAdminSaleIds(List<Map<String, Object>> sales) {
        Set<Long> ids = new LinkedHashSet<>();
        for (Map<String, Object> sale : sales) {
            if ("ADMIN".equals(String.valueOf(sale.get("customerType")))) {
                ids.add(((Number) sale.get("id")).longValue());
            }
        }
        return ids;
    }

    private static Map<String, Object> findAdminPlantByName(String adminToken, String plantName) {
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
                return plant;
            }
        }
        return fail("Plant not found via Admin API: " + plantName);
    }

    private static void updateAdminPlantQuantity(
            String adminToken,
            Map<String, Object> plant,
            int targetQuantity
    ) {
        long id = ((Number) plant.get("id")).longValue();
        Map<String, Object> updateBody = Map.of(
                "name", plant.get("name"),
                "categoryId", ((Number) plant.get("categoryId")).longValue(),
                "price", plant.get("price"),
                "quantity", targetQuantity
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
                "Failed to restore/set quantity for plant " + plant.get("name"));
    }
}
