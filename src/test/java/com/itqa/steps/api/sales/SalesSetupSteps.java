package com.itqa.steps.api.sales;

import com.itqa.utils.SalesTestData;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Data preparation, stock checks and cleanup shared by the sales and purchases scenarios. */
public class SalesSetupSteps {
    private final SalesTestData data;

    public SalesSetupSteps(SalesTestData data) { this.data = data; }

    @Given("a sales test plant {string} priced {string} with stock {int}")
    public void createPlant(String label, String price, int stock) { data.createPlant(label, price, stock); }

    @Given("the admin has sold {int} of {string}")
    public void adminHasSold(int quantity, String label) { data.sellAsAdmin(label, quantity); }

    @Given("the client has purchased {int} of {string}")
    public void clientHasPurchased(int quantity, String label) { data.purchaseAsClient(label, quantity); }

    @Given("a second client {string} has purchased {int} of {string}")
    public void secondClientHasPurchased(String prefix, int quantity, String label) {
        data.purchaseAs(data.registerClient(prefix), label, quantity);
    }

    @Then("the remaining stock of {string} is {int}")
    public void verifyStock(String label, int expected) {
        assertEquals(expected, data.stock(label), "Stock of " + label);
    }

    @After("@m03")
    public void cleanUp(Scenario scenario) {
        List<String> problems = data.cleanUp();
        if (!problems.isEmpty()) scenario.log("Cleanup problems: " + String.join("; ", problems));
    }
}
