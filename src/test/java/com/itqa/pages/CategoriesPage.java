package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.net.URI;
import java.util.List;

public final class CategoriesPage {
    private final Page page;
    private final Locator pageTitle;
    private final Locator pageAlert;
    private final Locator addCategoryButton;
    private final Locator searchInput;
    private final Locator parentFilter;
    private final Locator searchButton;
    private final Locator resetButton;
    private final Locator tableRows;
    private final Locator emptyCell;
    private final Locator listSummary;
    private final Locator confirmDialog;
    private final Locator confirmOk;
    private final Locator confirmCancel;

    public CategoriesPage(Page page) {
        this.page = page;
        this.pageTitle = page.getByTestId("page-title");
        this.pageAlert = page.getByTestId("page-alert");
        this.addCategoryButton = page.getByTestId("add-category");
        this.searchInput = page.getByTestId("category-search");
        this.parentFilter = page.getByTestId("category-parent-filter");
        this.searchButton = page.getByTestId("category-search-button");
        this.resetButton = page.getByTestId("category-reset-button");
        this.tableRows = page.locator("#categories-body tr[data-id]");
        this.emptyCell = page.getByTestId("categories-empty");
        this.listSummary = page.getByTestId("list-summary");
        this.confirmDialog = page.getByTestId("confirm-dialog");
        this.confirmOk = page.getByTestId("confirm-ok");
        this.confirmCancel = page.getByTestId("confirm-cancel");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/admin/categories");
        waitUntilLoaded();
    }

    public void waitUntilLoaded() {
        page.waitForURL("**/admin/categories**");
        pageTitle.waitFor();
        page.waitForFunction(
                "() => !document.querySelector('#categories-body')?.textContent?.includes('Loading')");
    }

    public void clickAddCategory() {
        addCategoryButton.click();
        page.waitForURL("**/admin/categories/add");
    }

    public void search(String term) {
        searchInput.fill(term);
        waitForCategoriesApi(() -> searchButton.click());
    }

    public void selectParentFilterByLabel(String label) {
        waitForCategoriesApi(() -> parentFilter.selectOption(new SelectOption().setLabel(label)));
    }

    public void clickReset() {
        waitForCategoriesApi(() -> resetButton.click());
    }

    public void clickSortBy(String sortKey) {
        waitForCategoriesApi(() ->
                page.locator("#categories-table thead th[data-sort='" + sortKey + "'] button").click());
    }

    private void waitForCategoriesApi(Runnable action) {
        var response = page.waitForResponse(
                res -> res.url().contains("/api/admin/categories?")
                        && "GET".equalsIgnoreCase(res.request().method()),
                action);
        response.finished();
        page.waitForFunction("() => document.querySelector('#list-summary')?.textContent !== null");
        // Allow JS renderRows() after response.json() to complete on the next animation frame
        page.evaluate("() => new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r)))");
    }

    public String searchInputValue() {
        return searchInput.inputValue();
    }

    public List<String> parentFilterOptions() {
        return parentFilter.locator("option").allInnerTexts();
    }

    public String alertText() {
        pageAlert.locator(".alert").waitFor();
        return pageAlert.innerText().trim();
    }

    public String summaryText() {
        return listSummary.innerText().trim();
    }

    public String currentPath() {
        return URI.create(page.url()).getPath();
    }

    public int dataRowCount() {
        return tableRows.count();
    }

    public boolean isEmptyStateVisible() {
        return emptyCell.isVisible();
    }

    public String emptyStateText() {
        emptyCell.waitFor();
        return emptyCell.innerText().trim();
    }

    public boolean hasCategoryNamed(String name) {
        return page.locator("#categories-body tr[data-id] td.category-name")
                .allInnerTexts()
                .stream()
                .anyMatch(t -> t.trim().equals(name));
    }

    public List<String> visibleParentCells() {
        return page.locator("#categories-body tr[data-id] td.category-parent")
                .allInnerTexts()
                .stream()
                .map(String::trim)
                .toList();
    }

    public List<Integer> visibleIds() {
        return page.locator("#categories-body tr[data-id] td:first-child")
                .allInnerTexts()
                .stream()
                .map(s -> Integer.parseInt(s.trim()))
                .toList();
    }

    public void clickDeleteAndCancel(String categoryName) {
        Locator row = rowByName(categoryName);
        row.locator("button.btn-delete").click();
        confirmDialog.waitFor();
        confirmCancel.click();
        confirmDialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    public void clickDeleteAndConfirm(String categoryName) {
        Locator row = rowByName(categoryName);
        row.locator("button.btn-delete").click();
        confirmDialog.waitFor();
        confirmOk.click();
        confirmDialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        pageAlert.locator(".alert").waitFor();
        waitUntilLoaded();
    }

    private Locator rowByName(String categoryName) {
        return page.locator("#categories-body tr[data-id]")
                .filter(new Locator.FilterOptions().setHasText(categoryName))
                .first();
    }
}
