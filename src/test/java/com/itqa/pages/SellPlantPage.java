package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import java.net.URI;
import java.util.List;

/** Admin Sell Plant form (SRS 6.5.2). */
public final class SellPlantPage {
    private final Page page;
    private final Locator form;
    private final Locator plant;
    private final Locator plantOptions;
    private final Locator quantity;
    private final Locator quantityError;
    private final Locator submit;

    public SellPlantPage(Page page) {
        this.page = page;
        this.form = page.getByTestId("sell-form");
        this.plant = page.getByTestId("sell-plant-select");
        this.plantOptions = plant.locator("option:not([value=''])");
        this.quantity = page.getByTestId("sell-quantity");
        this.quantityError = page.getByTestId("sell-quantity-error");
        this.submit = page.getByTestId("sell-submit");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/admin/sales/new");
        form.waitFor();
    }

    public void selectPlant(long id) { plant.selectOption(new SelectOption().setValue(String.valueOf(id))); }
    public void enterQuantity(String value) { quantity.fill(value); }
    public void submit() { submit.click(); }

    public void waitForSalesList() { page.waitForURL("**/admin/sales"); }

    public List<String> plantLabels() { return plantOptions.allTextContents().stream().map(String::trim).toList(); }

    public String quantityErrorText() {
        quantityError.waitFor();
        return quantityError.innerText().trim();
    }

    public String quantityErrorColour() {
        return (String) quantityError.evaluate("element => getComputedStyle(element).color");
    }

    public String path() { return URI.create(page.url()).getPath(); }
}
