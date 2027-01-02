package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Looks up one plant in the Client Plant Catalog, to check what an Admin change shows to customers. */
public final class PlantCatalogSearchPage {
    private final Page page;
    private final Locator cards;

    public PlantCatalogSearchPage(Page page) {
        this.page = page;
        this.cards = page.getByTestId("plant-grid").locator(".plant-card");
    }

    public void search(String name) {
        page.navigate(Config.baseUrl() + "/client/plants?search=" + URLEncoder.encode(name, StandardCharsets.UTF_8));
    }

    public String priceOf(String name) {
        return cards.filter(new Locator.FilterOptions()
                        .setHas(page.getByText(name, new Page.GetByTextOptions().setExact(true))))
                .locator(".plant-price").innerText().trim();
    }
}
