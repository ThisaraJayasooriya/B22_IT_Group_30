package com.itqa.utils;

import com.itqa.api.AuthApi;
import com.itqa.api.UsersApi;
import com.itqa.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Per-scenario state shared across Member 4 API and UI step classes via PicoContainer.
 * Tracks any client statuses modified during a scenario so they are restored afterwards.
 */
public final class UserTestState {
    private final Map<Long, String> originalStatuses = new LinkedHashMap<>();
    private String adminToken;
    private Long adminUserId;
    private String clientToken;
    private Long targetUserId;
    private String targetUsername;
    private String targetEmail;
    private String targetPassword;
    private Response lastResponse;

    public RequestSpecification baseSpec() {
        return new RequestSpecBuilder().setBaseUri(Config.baseUrl()).build();
    }

    public RequestSpecification authSpec(String token) {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    public String ensureAdminSession() {
        if (adminToken == null) {
            Response login = new AuthApi(baseSpec())
                    .loginAdmin(Config.adminUsername(), Config.adminPassword());
            if (login.statusCode() != 200) {
                throw new IllegalStateException("Admin login failed: HTTP " + login.statusCode() + " " + login.asString());
            }
            adminToken = login.jsonPath().getString("data.token");
            adminUserId = login.jsonPath().getLong("data.user.id");
        }
        return adminToken;
    }

    public long adminUserId() {
        ensureAdminSession();
        return adminUserId;
    }

    public UsersApi adminUsersApi() {
        return new UsersApi(authSpec(ensureAdminSession()));
    }

    public String obtainFreshClientToken(String username, String password) {
        Response login = new AuthApi(baseSpec()).loginClient(username, password);
        if (login.statusCode() != 200) {
            throw new IllegalStateException("Client login failed for " + username
                    + ": HTTP " + login.statusCode() + " " + login.asString());
        }
        return login.jsonPath().getString("data.token");
    }

    public String ensureDefaultClientToken() {
        if (clientToken == null) {
            ensureClientActiveByUsername(Config.clientUsername());
            clientToken = obtainFreshClientToken(Config.clientUsername(), Config.clientPassword());
        }
        return clientToken;
    }

    public Map<String, Object> findClientByUsername(String username) {
        Response res = adminUsersApi().listUsers(Map.of("search", username, "size", 100));
        if (res.statusCode() != 200) {
            throw new IllegalStateException("Failed to list users: HTTP " + res.statusCode());
        }
        List<Map<String, Object>> users = res.jsonPath().getList("data.content");
        for (Map<String, Object> user : users) {
            if (username.equalsIgnoreCase(String.valueOf(user.get("username")))) {
                return user;
            }
        }
        throw new IllegalStateException("Client user not found: " + username);
    }

    public List<Map<String, Object>> fetchAllClients() {
        Response res = adminUsersApi().listUsers(Map.of("size", 100));
        if (res.statusCode() != 200) {
            throw new IllegalStateException("Failed to fetch clients: HTTP " + res.statusCode());
        }
        return res.jsonPath().getList("data.content");
    }

    public Map<String, Object> findAnyOtherClient(String excludeUsername) {
        return fetchAllClients().stream()
                .filter(u -> !excludeUsername.equalsIgnoreCase(String.valueOf(u.get("username"))))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Need at least one client besides " + excludeUsername));
    }

    public void rememberOriginalStatus(long userId, String status) {
        originalStatuses.putIfAbsent(userId, status);
    }

    public void ensureClientActiveByUsername(String username) {
        Map<String, Object> user = findClientByUsername(username);
        long id = ((Number) user.get("id")).longValue();
        String status = String.valueOf(user.get("status"));
        if (!"ACTIVE".equals(status)) {
            Response res = adminUsersApi().activate(id);
            if (res.statusCode() != 200) {
                throw new IllegalStateException("Could not activate " + username + ": HTTP " + res.statusCode());
            }
        }
    }

    public void setClientStatus(long userId, String currentStatus, String desiredStatus) {
        rememberOriginalStatus(userId, currentStatus);
        if (desiredStatus.equals(currentStatus)) {
            return;
        }
        Response res = "ACTIVE".equals(desiredStatus)
                ? adminUsersApi().activate(userId)
                : adminUsersApi().deactivate(userId);
        if (res.statusCode() != 200) {
            throw new IllegalStateException("Could not set user " + userId + " to " + desiredStatus
                    + ": HTTP " + res.statusCode() + " " + res.asString());
        }
    }

    public void restoreStatusesAndLogout() {
        try {
            if (adminToken != null && !originalStatuses.isEmpty()) {
                UsersApi api = new UsersApi(authSpec(adminToken));
                for (Map.Entry<Long, String> entry : originalStatuses.entrySet()) {
                    long id = entry.getKey();
                    String original = entry.getValue();
                    if ("ACTIVE".equals(original)) {
                        api.activate(id);
                    } else if ("INACTIVE".equals(original)) {
                        api.deactivate(id);
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // Cleanup should never mask the original test result.
        } finally {
            try {
                if (adminToken != null) {
                    new AuthApi(baseSpec()).logoutAdmin(adminToken);
                }
            } catch (RuntimeException ignored) {
                // Best-effort token logout.
            }
            originalStatuses.clear();
            adminToken = null;
        }
    }

    public String clientToken() { return clientToken; }
    public void setClientToken(String clientToken) { this.clientToken = clientToken; }
    public Long targetUserId() { return targetUserId; }
    public void setTargetUserId(Long targetUserId) { this.targetUserId = targetUserId; }
    public String targetUsername() { return targetUsername; }
    public void setTargetUsername(String targetUsername) { this.targetUsername = targetUsername; }
    public String targetEmail() { return targetEmail; }
    public void setTargetEmail(String targetEmail) { this.targetEmail = targetEmail; }
    public String targetPassword() { return targetPassword; }
    public void setTargetPassword(String targetPassword) { this.targetPassword = targetPassword; }
    public Response lastResponse() { return lastResponse; }
    public void setLastResponse(Response lastResponse) { this.lastResponse = lastResponse; }
}
