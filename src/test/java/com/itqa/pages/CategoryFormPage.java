package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import java.util.List;

public final class CategoryFormPage {
    private final Page page;
    private final Locator formCard;
    private final Locator notFoundMessage;
    private final Locator nameInput;
    private final Locator nameError;
    private final Locator parentSelect;
    private final Locator saveButton;
    private final Locator cancelButton;

    public CategoryFormPage(Page page) {
        this.page = page;
        this.formCard = page.locator("#form-card");
        this.notFoundMessage = page.getByTestId("category-not-found");
        this.nameInput = page.getByTestId("category-name");
        this.nameError = page.getByTestId("category-name-error");
        this.parentSelect = page.getByTestId("category-parent");
        this.saveButton = page.getByTestId("category-save");
        this.cancelButton = page.getByTestId("category-cancel");
    }

    public void openAdd() {
        page.navigate(Config.baseUrl() + "/admin/categories/add");
        formCard.waitFor();
    }

    public void openEdit(long id) {
        page.navigate(Config.baseUrl() + "/admin/categories/edit/" + id);
        formCard.waitFor();
    }

    public void openEditNonExistent(long id) {
        page.navigate(Config.baseUrl() + "/admin/categories/edit/" + id);
        notFoundMessage.waitFor();
    }

    public void fillName(String name) {
        nameInput.fill(name);
    }

    public void selectParentByLabel(String label) {
        parentSelect.selectOption(new SelectOption().setLabel(label));
    }

    public void clearParent() {
        parentSelect.selectOption("");
    }

    public void clickSave() {
        saveButton.click();
    }

    public void clickCancel() {
        cancelButton.click();
    }

    public String nameErrorText() {
        nameError.waitFor();
        return nameError.innerText().trim();
    }

    public String notFoundText() {
        notFoundMessage.waitFor();
        return notFoundMessage.innerText().trim();
    }

    public List<String> parentOptions() {
        return parentSelect.locator("option").allInnerTexts();
    }
}
