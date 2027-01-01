package com.itqa.utils;

import com.itqa.api.AuthApi;
import com.itqa.api.PlantApi;
import com.itqa.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.path.json.config.JsonPathConfig.NumberReturnType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import static io.restassured.RestAssured.given;

/**
 * Per-scenario Plant Management test data (injected by PicoContainer).
 *
 * <p>Every plant name carries a tag that is unique to the scenario, so "M2-Mint" becomes, for example,
 * "M2kq7xz-Mint". Scenarios therefore never depend on, change or delete plants they did not create.
 */
public final class M02TestDataSupport {
    private static final String SEED_FILE = "/data/m02-plants.csv";
    private static final String TAG_CHARS = "bcdfghjkmnpqrstvwxz23456789";
    private static final int TAG_LENGTH = 5;
    /** Parent of each sub-category named in the manual test case preconditions. */
    private static final Map<String, String> PARENT_OF = Map.of(
            "Ferns", "Indoor", "Succulent", "Indoor", "Flowering", "Outdoor", "Herbs", "Outdoor");

    private final Map<String, Long> plantIds = new LinkedHashMap<>();
    private final Set<Long> createdPlantIds = new LinkedHashSet<>();
    private final List<Long> createdSaleIds = new ArrayList<>();
    private final List<Long> createdCategoryIds = new ArrayList<>();
    private final Map<String, Long> categoryIds = new HashMap<>();
    private String adminToken;
    private String tag;

    // ---- API access ------------------------------------------------------------------------

    public RequestSpecification guestSpec() {
        return new RequestSpecBuilder().setBaseUri(Config.baseUrl()).build();
    }

    public RequestSpecification adminSpec() {
        if (adminToken == null) adminToken = new AuthApi(guestSpec()).adminToken();
        return bearer(adminToken);
    }

    public RequestSpecification clientSpec() {
        return bearer(new AuthApi(guestSpec()).clientToken());
    }

    public PlantApi plants() {
        return new PlantApi(adminSpec());
    }

    private RequestSpecification bearer(String token) {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    /** Reads numbers as BigDecimal so the two saved decimals of a price stay visible (12.50, not 12.5). */
    public static JsonPath json(Response response) {
        return response.jsonPath(JsonPathConfig.jsonPathConfig().numberReturnType(NumberReturnType.BIG_DECIMAL));
    }

    // ---- Unique names ----------------------------------------------------------------------

    /**
     * Makes a documented name or search text unique to this scenario, keeping its letter case and any
     * surrounding spaces: "M2-Mint" gets the tag after "M2", any other name gets it as a suffix.
     */
    public String unique(String documented) {
        String core = documented.strip();
        if (core.isEmpty()) return documented;
        String tagged = core.regionMatches(true, 0, "M2-", 0, 3)
                ? core.substring(0, 2) + tag() + core.substring(2)
                : core + " " + tag();
        return documented.replace(core, tagged);
    }

    /** A plant name of exactly the given length that no plant uses yet. */
    public String uniqueNameOfLength(int length) {
        if (length > TAG_LENGTH + 1) {
            return "QA Maximum Length Plant 56".substring(0, length - TAG_LENGTH - 1) + " " + tag();
        }
        for (int attempt = 0; attempt < 50; attempt++) {
            String candidate = randomText(length);
            if (findPlantId(candidate) == null) return candidate;
        }
        throw new IllegalStateException("No free plant name of length " + length);
    }

    private String tag() {
        for (int attempt = 0; tag == null && attempt < 20; attempt++) {
            String candidate = randomText(TAG_LENGTH);
            if (list(Map.of("search", candidate)).getInt("data.totalElements") == 0) tag = candidate;
        }
        return Objects.requireNonNull(tag, "Could not find an unused test data tag");
    }

    private static String randomText(int length) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(TAG_CHARS.charAt(ThreadLocalRandom.current().nextInt(TAG_CHARS.length())));
        }
        return text.toString();
    }

    // ---- Categories ------------------------------------------------------------------------

    /** ID of a documented category. Creates it (and removes it afterwards) only when it is missing. */
    public long categoryId(String name) {
        return categoryIds.computeIfAbsent(name, this::findOrCreateCategory);
    }

    private Long findOrCreateCategory(String name) {
        String parent = PARENT_OF.get(name);
        Response response = parent == null ? plants().mainCategories() : plants().subCategories();
        for (Map<String, Object> category : json(response).<Map<String, Object>>getList("data")) {
            if (name.equals(category.get("name")) && Objects.equals(parent, category.get("parentName"))) {
                return ((Number) category.get("id")).longValue();
            }
        }
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        if (parent != null) body.put("parentId", categoryId(parent));
        long id = createdId(given().spec(adminSpec()).contentType(ContentType.JSON).body(body)
                .when().post("/api/admin/categories"), "category " + name);
        createdCategoryIds.add(id);
        return id;
    }

    public List<String> subCategoryNames() {
        return json(plants().subCategories()).getList("data.name");
    }

    // ---- Plants and sales ------------------------------------------------------------------

    public static Map<String, Object> plantBody(String name, long categoryId, Object price, Object quantity) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryId);
        body.put("price", price);
        body.put("quantity", quantity);
        return body;
    }

    /** Creates the eight documented M2 seed plants in their documented order. */
    public void createSeedPlants() {
        var stream = Objects.requireNonNull(getClass().getResourceAsStream(SEED_FILE), SEED_FILE);
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            for (String line : reader.lines().skip(1).filter(row -> !row.isBlank()).toList()) {
                String[] column = line.split(",");
                createPlant(column[0], column[1], column[2], Integer.parseInt(column[3]));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + SEED_FILE, e);
        }
    }

    public long createPlant(String documentedName, String category, String price, int quantity) {
        Response response = plants().create(
                plantBody(unique(documentedName), categoryId(category), new BigDecimal(price), quantity));
        long id = createdId(response, "plant " + documentedName);
        createdPlantIds.add(id);
        plantIds.put(documentedName, id);
        return id;
    }

    public long plantId(String documentedName) {
        return Objects.requireNonNull(plantIds.get(documentedName), "Not created here: " + documentedName);
    }

    /** Registers a plant created by the step under test so that it is cleaned up. */
    public void trackIfCreated(Response response) {
        if (response.statusCode() == 201) createdPlantIds.add(json(response).getLong("data.id"));
    }

    public void trackSale(long saleId) {
        createdSaleIds.add(saleId);
    }

    public Response sell(long plantId, int quantity) {
        Response response = given().spec(adminSpec()).contentType(ContentType.JSON)
                .body(Map.of("plantId", plantId, "quantity", quantity)).when().post("/api/admin/sales");
        if (response.statusCode() == 201) trackSale(json(response).getLong("data.id"));
        return response;
    }

    public Response deleteSale(long saleId) {
        Response response = given().spec(adminSpec()).when().delete("/api/admin/sales/{id}", saleId);
        if (response.statusCode() == 200) createdSaleIds.remove(saleId);
        return response;
    }

    /** ID of the plant with exactly this name (ignoring case), or null. */
    public Long findPlantId(String exactName) {
        for (Map<String, Object> plant : json(listResponse(Map.of("search", exactName, "size", 100)))
                .<Map<String, Object>>getList("data.content")) {
            if (exactName.equalsIgnoreCase((String) plant.get("name"))) return ((Number) plant.get("id")).longValue();
        }
        return null;
    }

    /** Fails fast when a fixed invalid name (for example "AB") is already in the database. */
    public void requireAbsent(String exactName) {
        if (!exactName.isBlank() && findPlantId(exactName) != null) {
            throw new IllegalStateException("Precondition not met: a plant named '" + exactName + "' already exists");
        }
    }

    /** True when the plant was saved. A plant saved by a defect is registered for cleanup. */
    public boolean wasSaved(String exactName) {
        Long id = findPlantId(exactName);
        if (id != null) createdPlantIds.add(id);
        return id != null;
    }

    public int totalPlants() {
        return list(Map.of("size", 1)).getInt("data.totalElements");
    }

    private JsonPath list(Map<String, ?> params) {
        return json(listResponse(params));
    }

    private Response listResponse(Map<String, ?> params) {
        Response response = plants().list(params);
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Plant list failed: " + response.statusCode() + " " + response.asString());
        }
        return response;
    }

    private static long createdId(Response response, String what) {
        if (response.statusCode() != 201) {
            throw new IllegalStateException("Could not create " + what + ": "
                    + response.statusCode() + " " + response.asString());
        }
        return json(response).getLong("data.id");
    }

    // ---- Cleanup ---------------------------------------------------------------------------

    /** Deletes only what this scenario created: sales, then plants, then categories. */
    public void cleanup() {
        List<String> leftovers = new ArrayList<>();
        for (Long saleId : List.copyOf(createdSaleIds)) check(deleteSale(saleId), "sale " + saleId, leftovers);
        if (tag != null) {
            // Also finds plants created through the UI. The tag matched no plant before this scenario.
            for (Object id : list(Map.of("search", tag, "size", 100)).getList("data.content.id")) {
                createdPlantIds.add(((Number) id).longValue());
            }
        }
        for (Long plantId : createdPlantIds) check(plants().delete(plantId), "plant " + plantId, leftovers);
        Collections.reverse(createdCategoryIds);
        for (Long categoryId : createdCategoryIds) {
            check(given().spec(adminSpec()).when().delete("/api/admin/categories/{id}", categoryId),
                    "category " + categoryId, leftovers);
        }
        createdPlantIds.clear();
        createdCategoryIds.clear();
        if (!leftovers.isEmpty()) throw new IllegalStateException("Test data not cleaned up: " + leftovers);
    }

    private static void check(Response response, String what, List<String> leftovers) {
        if (response.statusCode() != 200 && response.statusCode() != 404) {
            leftovers.add(what + " (HTTP " + response.statusCode() + ")");
        }
    }
}
