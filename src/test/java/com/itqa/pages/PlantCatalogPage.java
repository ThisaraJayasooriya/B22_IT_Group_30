package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class PlantCatalogPage {

    private static final Set<String> SORT_VALUES = Set.of(
            "name-asc", "name-desc", "price-asc", "price-desc"
    );

    private final Page page;
    private final Locator searchInput;
    private final Locator searchButton;
    private final Locator categoryFilter;
    private final Locator sortFilter;
    private final Locator resetButton;
    private final Locator plantGrid;
    private final Locator plantCards;
    private final Locator pagination;

    public PlantCatalogPage(Page page) {
        this.page = page;
        this.searchInput = page.getByTestId("catalog-search");
        this.searchButton = page.getByTestId("catalog-search-button");
        this.categoryFilter = page.getByTestId("catalog-category-filter");
        this.sortFilter = page.getByTestId("catalog-sort");
        this.resetButton = page.getByTestId("catalog-reset-button");
        this.plantGrid = page.getByTestId("plant-grid");
        this.plantCards = plantGrid.locator(".plant-card");
        this.pagination = page.getByTestId("pagination");
    }

    public void openCatalog() {
        page.navigate(Config.baseUrl() + "/client/plants");
        waitForLoaded();
    }

    public void waitForLoaded() {
        searchInput.waitFor();
        waitForGridReady();
    }

    public void searchPlant(String name) {
        searchInput.fill(name);
        waitForCatalogReload(searchButton::click);
    }

    public void filterByCategory(String categoryLabel) {
        String optionLabel = resolveCategoryOptionLabel(categoryLabel);
        waitForCatalogReload(
                () -> categoryFilter.selectOption(new SelectOption().setLabel(optionLabel))
        );
    }

    public void sortBy(String sortOption) {
        waitForCatalogReload(() -> {
            if (SORT_VALUES.contains(sortOption)) {
                sortFilter.selectOption(new SelectOption().setValue(sortOption));
            } else {
                sortFilter.selectOption(new SelectOption().setLabel(sortOption));
            }
        });
    }

    public void resetFilters() {
        waitForCatalogReload(resetButton::click);
    }

    public void goToPage(int pageNumber) {
        Locator targetButton = pagination.locator("button.page-link")
                .filter(new Locator.FilterOptions()
                        .setHasText(Pattern.compile("^" + pageNumber + "$")));
        waitForCatalogReload(targetButton::click);
    }

    public void clickNextPage() {
        Locator nextButton = pagination.locator("button.page-link")
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Next$")));
        waitForCatalogReload(nextButton::click);
    }

    public void clickPreviousPage() {
        Locator prevButton = pagination.locator("button.page-link")
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Previous$")));
        waitForCatalogReload(prevButton::click);
    }

    public boolean isPaginationVisible() {
        return pagination.locator("ul.pagination").isVisible();
    }

    public int getActivePageNumber() {
        Locator activeItem = pagination.locator("li.page-item.active button.page-link");
        if (!activeItem.isVisible()) {
            return 1;
        }
        return Integer.parseInt(activeItem.innerText().trim());
    }

    public int getPlantCount() {
        waitForGridReady();
        return plantCards.count();
    }

    public List<String> getPlantNames() {
        waitForGridReady();
        return plantCards.locator(".plant-name").allInnerTexts();
    }

    public List<String> getPlantPrices() {
        waitForGridReady();
        return plantCards.locator(".plant-price").allInnerTexts();
    }

    public List<String> getDisplayedCategories() {
        waitForGridReady();
        return plantCards.locator(".plant-category").allInnerTexts();
    }

    public Map<String, List<String>> getCategoryDropdownHierarchy() {
        Map<String, List<String>> hierarchy = new LinkedHashMap<>();
        Locator groups = categoryFilter.locator("optgroup");
        int groupCount = groups.count();
        for (int i = 0; i < groupCount; i++) {
            Locator group = groups.nth(i);
            String mainName = group.getAttribute("label");
            String allLabel = "All " + mainName;
            List<String> subCategories = group.locator("option").allTextContents().stream()
                    .map(String::trim)
                    .filter(text -> !text.equals(allLabel))
                    .toList();
            hierarchy.put(mainName, subCategories);
        }
        return hierarchy;
    }

    public boolean hasAllOptionForMainCategory(String mainName) {
        Locator group = categoryFilter.locator("optgroup[label='" + mainName + "']");
        if (group.count() == 0) {
            return false;
        }
        List<String> options = group.locator("option").allTextContents().stream()
                .map(String::trim)
                .toList();
        return !options.isEmpty() && options.get(0).equals("All " + mainName);
    }

    public boolean isEmptyStateVisible() {
        Locator emptyBox = plantGrid.getByTestId("catalog-empty");
        emptyBox.waitFor();
        return emptyBox.isVisible();
    }

    public String getEmptyStateMessage() {
        return plantGrid.getByTestId("catalog-empty").innerText();
    }

    public String getSearchInputValue() {
        return searchInput.inputValue();
    }

    public String getSelectedSortValue() {
        return sortFilter.inputValue();
    }

    public String getSelectedCategoryValue() {
        return categoryFilter.inputValue();
    }

    public String getSelectedCategoryLabel() {
        return (String) categoryFilter.evaluate("el => el.options[el.selectedIndex]?.text ?? ''");
    }

    public String getPlantCategory(String name) {
        return getPlantCard(name)
                .locator(".plant-category")
                .innerText();
    }

    public String getPlantPrice(String name) {
        return getPlantCard(name)
                .locator(".plant-price")
                .innerText();
    }

    public String getStockBadgeText(String name) {
        return getPlantCard(name)
                .locator(".stock-badge")
                .innerText();
    }

    public String getStockBadgeColor(String name) {
        return (String) getPlantCard(name)
                .locator(".stock-badge")
                .evaluate("el => getComputedStyle(el).backgroundColor");
    }

    public boolean isBuyEnabled(String name) {
        return getPlantCard(name)
                .locator(".btn-buy")
                .isEnabled();
    }

    public void clickBuy(String name) {
        getPlantCard(name)
                .locator(".btn-buy")
                .click();
    }

    public void openPlantDetails(String name) {
        getPlantCard(name)
                .locator(".plant-name")
                .click();
    }

    private Locator getPlantCard(String name) {
        waitForGridReady();
        Locator exactName = page.locator(".plant-name")
                .filter(new Locator.FilterOptions()
                        .setHasText(exactTextPattern(name)));

        return plantCards.filter(new Locator.FilterOptions().setHas(exactName));
    }

    private String resolveCategoryOptionLabel(String categoryLabel) {
        Locator directOption = categoryFilter.locator("option")
                .filter(new Locator.FilterOptions()
                        .setHasText(exactTextPattern(categoryLabel)));
        if (directOption.count() > 0) {
            return categoryLabel;
        }
        String mainGroupOption = "All " + categoryLabel;
        Locator allMainOption = categoryFilter.locator("option")
                .filter(new Locator.FilterOptions()
                        .setHasText(exactTextPattern(mainGroupOption)));
        if (allMainOption.count() > 0) {
            return mainGroupOption;
        }
        return categoryLabel;
    }

    private static Pattern exactTextPattern(String text) {
        String escaped = text.replaceAll("([\\\\.^$|?*+()\\[\\]{}])", "\\\\$1");
        return Pattern.compile("^" + escaped + "$");
    }

    private void waitForCatalogReload(Runnable trigger) {
        page.waitForResponse(
                response -> response.url().contains("/api/client/public/plants")
                        && response.request().method().equals("GET"),
                trigger
        );
        page.evaluate("() => new Promise(resolve => setTimeout(resolve, 0))");
        waitForGridReady();
    }

    private void waitForGridReady() {
        plantGrid.waitFor();
        plantGrid.locator(".plant-card, [data-testid='catalog-empty']").first().waitFor();
    }
}
