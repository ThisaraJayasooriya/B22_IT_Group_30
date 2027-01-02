package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import java.util.List;
import java.util.Map;

/** Admin Add / Edit Plant page (SRS 6.4.2). */
public final class PlantFormPage {
    private final Page page;
    private final Locator form;
    private final Locator name;
    private final Locator category;
    private final Locator price;
    private final Locator quantity;
    private final Locator save;
    private final Locator cancel;
    private final Locator notFound;
    private final Map<String, Locator> errors;

    public PlantFormPage(Page page) {
        this.page = page;
        this.form = page.getByTestId("plant-form");
        this.name = page.getByLabel("Plant Name");
        this.category = page.getByLabel("Category");
        this.price = page.getByLabel("Price");
        this.quantity = page.getByLabel("Quantity");
        this.save = page.getByTestId("plant-save");
        this.cancel = page.getByTestId("plant-cancel");
        this.notFound = page.getByTestId("plant-not-found");
        this.errors = Map.of(
                "Plant Name", page.getByTestId("plant-name-error"),
                "Category", page.getByTestId("plant-category-error"),
                "Price", page.getByTestId("plant-price-error"),
                "Quantity", page.getByTestId("plant-quantity-error"));
    }

    public void openAdd() {
        page.navigate(Config.baseUrl() + "/admin/plants/add");
        waitUntilLoaded();
    }

    public void openUnknown(long id) {
        page.navigate(Config.baseUrl() + "/admin/plants/edit/" + id);
        notFound.waitFor();
    }

    public void waitUntilLoaded() {
        form.waitFor();
    }

    public void fill(String plantName, String categoryName, String plantPrice, String plantQuantity) {
        enterName(plantName);
        selectCategory(categoryName);
        enterPrice(plantPrice);
        enterQuantity(plantQuantity);
    }

    public void enterName(String value) { name.fill(value); }
    public void enterPrice(String value) { price.fill(value); }
    public void enterQuantity(String value) { quantity.fill(value); }
    public void selectCategory(String label) { category.selectOption(new SelectOption().setLabel(label)); }
    public void clearCategory() { category.selectOption(""); }
    public void cancel() { cancel.click(); }

    /** Saves and waits for either outcome: an error on this page or the redirect to the list. */
    public void save() {
        save.click();
        page.waitForFunction("() => location.pathname === '/admin/plants'"
                + " || document.querySelector('#plant-form .is-invalid, #page-alert .alert')");
    }

    public boolean allFieldsShown() {
        return name.isVisible() && category.isVisible() && price.isVisible() && quantity.isVisible();
    }

    public String name() { return name.inputValue(); }
    public String category() { return category.locator("option:checked").innerText().trim(); }
    public String price() { return price.inputValue(); }
    public String quantity() { return quantity.inputValue(); }
    public String notFoundMessage() { return notFound.innerText().trim(); }

    /** Category names offered, without the "Select a category" placeholder. */
    public List<String> categoryOptions() {
        return category.locator("option:not([value=''])").allInnerTexts().stream().map(String::trim).toList();
    }

    /** The message below a field, or an empty text when none is shown. */
    public String error(String field) {
        Locator message = errors.get(field);
        return message.isVisible() ? message.innerText().trim() : "";
    }

    public boolean errorIsRed(String field) {
        return (Boolean) errors.get(field).evaluate("e => { const [r, g, b] = getComputedStyle(e).color"
                + ".match(/\\d+/g).map(Number); return r > 150 && r > 2 * g && r > 2 * b; }");
    }
}
