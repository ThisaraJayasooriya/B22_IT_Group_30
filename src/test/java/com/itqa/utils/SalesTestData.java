package com.itqa.utils;

import com.itqa.api.AuthApi;
import com.itqa.api.PurchasesApi;
import com.itqa.api.SalesApi;
import com.itqa.api.SalesSupportApi;
import com.itqa.base.BaseApiTest;
import com.itqa.config.Config;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Scenario-scoped data for sales and purchases. PicoContainer creates one instance per scenario.
 * Every plant gets a unique suffix, so a scenario never depends on records that already exist,
 * and cleanup removes only the records this scenario created.
 */
public class SalesTestData extends BaseApiTest {
    private static final ZoneId STORE_ZONE = ZoneId.of("Asia/Colombo");
    private static final int MAX_PAGE_SIZE = 100;

    public record TestPlant(long id, String name, long categoryId) {}
    public record TestClient(long id, String username, String password, String token) {}

    private final String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 7);
    private final Map<String, TestPlant> plants = new LinkedHashMap<>();
    private final Map<String, TestClient> clients = new LinkedHashMap<>();
    private final List<Long> registeredIds = new ArrayList<>();
    private final Map<String, Map<String, Object>> recorded = new HashMap<>();
    private String adminToken;
    private String clientToken;
    private Response lastResponse;

    public SalesApi sales() { return new SalesApi(authenticatedRequest(adminToken())); }
    public SalesSupportApi adminSupport() { return new SalesSupportApi(authenticatedRequest(adminToken())); }
    public SalesSupportApi publicSupport() { return new SalesSupportApi(request()); }
    public PurchasesApi purchases() { return new PurchasesApi(authenticatedRequest(clientToken())); }
    public PurchasesApi purchasesOf(TestClient client) {
        return new PurchasesApi(authenticatedRequest(client.token()));
    }

    public Response lastResponse() { return lastResponse; }
    public void lastResponse(Response response) { lastResponse = response; }
    public String suffix() { return suffix; }

    public TestPlant createPlant(String label, String price, int stock) {
        List<Map<String, Object>> categories = require(adminSupport().subCategories(), 200).jsonPath().getList("data");
        if (categories.isEmpty()) {
            throw new IllegalStateException("Test data problem: the application needs at least one sub-category");
        }
        long categoryId = ((Number) categories.get(0).get("id")).longValue();
        String name = label + " " + suffix;
        Response created = require(adminSupport().createPlant(
                plantBody(name, categoryId, new BigDecimal(price), stock)), 201);
        TestPlant plant = new TestPlant(created.jsonPath().getLong("data.id"), name, categoryId);
        plants.put(label, plant);
        return plant;
    }

    public TestPlant plant(String label) {
        TestPlant plant = plants.get(label);
        if (plant == null) throw new IllegalStateException("No test plant was created for " + label);
        return plant;
    }

    public int stock(String label) {
        return require(adminSupport().plant(plant(label).id()), 200).jsonPath().getInt("data.quantity");
    }

    /** Changes only the price, sending the current name, category and quantity back unchanged. */
    public void changePrice(String label, String price) {
        TestPlant plant = plant(label);
        require(adminSupport().updatePlant(plant.id(),
                plantBody(plant.name(), plant.categoryId(), new BigDecimal(price), stock(label))), 200);
    }

    public void sellAsAdmin(String label, int quantity) {
        Response response = require(sales().create(
                Map.of("plantId", plant(label).id(), "quantity", quantity)), 201);
        record(label, response);
    }

    public void purchaseAsClient(String label, int quantity) {
        record(label, require(purchases().create(plant(label).id(), quantity), 201));
    }

    public void purchaseAs(TestClient client, String label, int quantity) {
        record(label, require(purchasesOf(client).create(plant(label).id(), quantity), 201));
    }

    private void record(String label, Response response) {
        recorded.put(label, response.jsonPath().getMap("data"));
    }

    /** The latest sale or purchase made for the plant during the Given steps. */
    public Map<String, Object> recorded(String label) {
        Map<String, Object> value = recorded.get(label);
        if (value == null) throw new IllegalStateException("No sale or purchase was recorded for " + label);
        return value;
    }

    public TestClient registerClient(String prefix) {
        String username = prefix + "_" + suffix;
        String password = "Qa1@" + UUID.randomUUID().toString().substring(0, 8);
        Response created = require(publicSupport().registerFromWeb(Map.of(
                "fullName", "Member Three Client",
                "email", username + "@qatraining.local",
                "username", username,
                "password", password,
                "confirmPassword", password)), 201);
        long id = created.jsonPath().getLong("data.id");
        registeredIds.add(id);
        Response login = require(new AuthApi(request()).loginClient(username, password), 200);
        TestClient client = new TestClient(id, username, password,
                login.jsonPath().getString("data.token"));
        clients.put(prefix, client);
        return client;
    }

    public TestClient client(String prefix) {
        TestClient client = clients.get(prefix);
        if (client == null) throw new IllegalStateException("No test client was registered for " + prefix);
        return client;
    }

    /** Reads every page of the sales list for the given filters. */
    public List<Map<String, Object>> allSales(Map<String, ?> filters) {
        List<Map<String, Object>> rows = new ArrayList<>();
        int page = 1;
        int totalPages;
        do {
            Map<String, Object> query = new HashMap<>(filters);
            query.put("page", page);
            query.put("size", MAX_PAGE_SIZE);
            Response response = require(sales().list(query), 200);
            rows.addAll(response.jsonPath().getList("data.content"));
            totalPages = response.jsonPath().getInt("data.totalPages");
            page++;
        } while (page <= totalPages);
        return rows;
    }

    public List<Map<String, Object>> salesOf(String label) {
        return allSales(Map.of("search", plant(label).name()));
    }

    public int totalSales() {
        return require(sales().list(Map.of("size", 1)), 200).jsonPath().getInt("data.totalElements");
    }

    public static long id(Map<String, Object> row) { return ((Number) row.get("id")).longValue(); }
    public static BigDecimal amount(Object value) { return new BigDecimal(String.valueOf(value)); }

    /** Sri Lanka date and time as the SRS displays it, e.g. "26 Nov 2026, 09:42". */
    public static String storeDateTime(String utcInstant) {
        return storeTime(utcInstant).format(DateTimeFormatter.ofPattern("dd MMM uuuu, HH:mm", Locale.ENGLISH));
    }

    public static ZonedDateTime storeTime(String utcInstant) { return Instant.parse(utcInstant).atZone(STORE_ZONE); }

    /** Deletes only this scenario's sales and plants, and deactivates the clients it registered. */
    public List<String> cleanUp() {
        List<String> problems = new ArrayList<>();
        for (Map.Entry<String, TestPlant> entry : plants.entrySet()) {
            try {
                for (Map<String, Object> sale : salesOf(entry.getKey())) {
                    if (((Number) sale.get("plantId")).longValue() == entry.getValue().id()) {
                        require(sales().delete(id(sale)), 200);
                    }
                }
                require(adminSupport().deletePlant(entry.getValue().id()), 200);
            } catch (RuntimeException e) {
                problems.add("Could not remove " + entry.getValue().name() + ": " + e.getMessage());
            }
        }
        for (long id : registeredIds) {
            try {
                require(adminSupport().deactivateUser(id), 200);
            } catch (RuntimeException e) {
                problems.add("Could not deactivate user " + id + ": " + e.getMessage());
            }
        }
        return problems;
    }

    private String adminToken() {
        if (adminToken == null) adminToken = new AuthApi(request()).adminToken();
        return adminToken;
    }

    private String clientToken() {
        if (clientToken == null) {
            clientToken = new AuthApi(request()).clientToken();
        }
        return clientToken;
    }

    public String clientUsername() { return Config.clientUsername(); }

    private static Map<String, Object> plantBody(String name, long categoryId, BigDecimal price, int quantity) {
        return Map.of("name", name, "categoryId", categoryId, "price", price, "quantity", quantity);
    }

    private static Response require(Response response, int status) {
        if (response.statusCode() != status) {
            throw new IllegalStateException("Test data request returned HTTP " + response.statusCode()
                    + " instead of " + status + ": " + response.asString());
        }
        return response;
    }
}
