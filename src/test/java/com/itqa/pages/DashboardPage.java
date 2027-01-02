package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.math.BigDecimal;
import java.net.URI;

public final class DashboardPage {
    private final Page page;
    private final Locator pageTitle;
    private final Locator mainCategories;
    private final Locator subCategories;
    private final Locator totalPlants;
    private final Locator lowStock;
    private final Locator totalSales;
    private final Locator totalRevenue;
    private final Locator totalUsers;
    private final Locator activeUsers;
    private final Locator inactiveUsers;
    private final Locator viewUsersLink;
    private final Locator dashboardNavLink;
    private final Locator headerBrandTitle;

    public DashboardPage(Page page) {
        this.page = page;
        this.pageTitle = page.getByTestId("page-title");
        this.mainCategories = page.getByTestId("dashboard-main-categories");
        this.subCategories = page.getByTestId("dashboard-sub-categories");
        this.totalPlants = page.getByTestId("dashboard-total-plants");
        this.lowStock = page.getByTestId("dashboard-low-stock");
        this.totalSales = page.getByTestId("dashboard-total-sales");
        this.totalRevenue = page.getByTestId("dashboard-total-revenue");
        this.totalUsers = page.getByTestId("dashboard-total-users");
        this.activeUsers = page.getByTestId("dashboard-active-users");
        this.inactiveUsers = page.getByTestId("dashboard-inactive-users");
        this.viewUsersLink = page.getByTestId("dashboard-link-users");
        this.dashboardNavLink = page.locator("#admin-menu a[href='/admin/dashboard']");
        this.headerBrandTitle = page.locator("header .navbar-brand span");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/admin/dashboard");
        waitUntilLoaded();
    }

    public void openAsGuest() {
        page.navigate(Config.baseUrl() + "/admin/dashboard");
        page.waitForURL("**/admin/login");
    }

    public void waitUntilLoaded() {
        page.waitForURL("**/admin/dashboard");
        pageTitle.waitFor();
        page.waitForFunction(
                "() => { const el = document.querySelector('[data-testid=\"dashboard-main-categories\"]');"
                        + " return el && el.textContent.trim() !== '' && el.textContent.trim() !== '…'; }");
    }

    public boolean isDashboardMenuActive() {
        String classes = dashboardNavLink.getAttribute("class");
        return classes != null && classes.contains("active");
    }

    public int mainCategoriesCount() { return parseInt(mainCategories.innerText()); }
    public int subCategoriesCount() { return parseInt(subCategories.innerText()); }
    public int totalPlantsCount() { return parseInt(totalPlants.innerText()); }
    public int lowStockCount() { return parseInt(lowStock.innerText()); }
    public int totalSalesCount() { return parseInt(totalSales.innerText()); }
    public String totalRevenueText() { return totalRevenue.innerText().trim(); }
    public BigDecimal totalRevenueAmount() {
        return new BigDecimal(totalRevenueText().replace(",", ""));
    }
    public int totalUsersCount() { return parseInt(totalUsers.innerText()); }
    public int activeUsersCount() { return parseInt(activeUsers.innerText()); }
    public int inactiveUsersCount() { return parseInt(inactiveUsers.innerText()); }

    public void clickViewUsers() {
        viewUsersLink.click();
        page.waitForLoadState();
        pageTitle.waitFor();
    }

    public String headerBrandText() {
        return headerBrandTitle.innerText().trim();
    }

    public String currentPath() {
        return URI.create(page.url()).getPath();
    }

    private int parseInt(String text) {
        return Integer.parseInt(text.trim().replace(",", ""));
    }
}
