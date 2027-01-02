package com.itqa.utils;

import io.restassured.response.Response;
import java.util.concurrent.atomic.AtomicLong;

public final class Member6Context {
    private static final AtomicLong SEQ = new AtomicLong(System.currentTimeMillis() % 1_000_000L);

    private Response lastResponse;
    private String registeredUsername;
    private String registeredEmail;
    private String registeredFullName;
    private String registeredPassword;
    private long plantId;
    private String plantName;
    private double unitPrice;
    private int initialStock;
    private int initialSalesCount;
    private String adminToken;
    private String clientToken;

    public String uniqueToken() {
        return String.valueOf(SEQ.incrementAndGet());
    }

    public Response lastResponse() { return lastResponse; }
    public void setLastResponse(Response lastResponse) { this.lastResponse = lastResponse; }

    public String registeredUsername() { return registeredUsername; }
    public void setRegisteredUsername(String registeredUsername) { this.registeredUsername = registeredUsername; }

    public String registeredEmail() { return registeredEmail; }
    public void setRegisteredEmail(String registeredEmail) { this.registeredEmail = registeredEmail; }

    public String registeredFullName() { return registeredFullName; }
    public void setRegisteredFullName(String registeredFullName) { this.registeredFullName = registeredFullName; }

    public String registeredPassword() { return registeredPassword; }
    public void setRegisteredPassword(String registeredPassword) { this.registeredPassword = registeredPassword; }

    public long plantId() { return plantId; }
    public void setPlantId(long plantId) { this.plantId = plantId; }

    public String plantName() { return plantName; }
    public void setPlantName(String plantName) { this.plantName = plantName; }

    public double unitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int initialStock() { return initialStock; }
    public void setInitialStock(int initialStock) { this.initialStock = initialStock; }

    public int initialSalesCount() { return initialSalesCount; }
    public void setInitialSalesCount(int initialSalesCount) { this.initialSalesCount = initialSalesCount; }

    public String adminToken() { return adminToken; }
    public void setAdminToken(String adminToken) { this.adminToken = adminToken; }

    public String clientToken() { return clientToken; }
    public void setClientToken(String clientToken) { this.clientToken = clientToken; }
}
