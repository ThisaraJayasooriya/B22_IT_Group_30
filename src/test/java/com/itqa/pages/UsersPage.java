package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.List;

/**
 * Page Object for the Admin User Management page (/admin/users).
 * Owns locators, user actions and waits; assertions stay in step definitions.
 */
public final class UsersPage {
    private final Page page;
    private final Locator pageTitle;
    private final Locator alertBanner;
    private final Locator searchInput;
    private final Locator statusFilter;
    private final Locator searchButton;
    private final Locator resetButton;
    private final Locator table;
    private final Locator tableHeaders;
    private final Locator bodyRows;
    private final Locator emptyRow;
    private final Locator summary;
    private final Locator paginationNav;
    private final Locator pageButtons;
    private final Locator brandText;
    private final Locator confirmDialog;
    private final Locator confirmTitle;
    private final Locator confirmMessage;
    private final Locator confirmOkButton;
    private final Locator confirmCancelButton;
    private final Locator confirmCloseButton;

    public UsersPage(Page page) {
        this.page = page;
        this.pageTitle = page.getByTestId("page-title");
        this.alertBanner = page.getByTestId("page-alert");
        this.searchInput = page.getByTestId("user-search");
        this.statusFilter = page.getByTestId("user-status-filter");
        this.searchButton = page.getByTestId("user-search-button");
        this.resetButton = page.getByTestId("user-reset-button");
        this.table = page.getByTestId("users-table");
        this.tableHeaders = table.locator("thead th");
        this.bodyRows = table.locator("tbody tr");
        this.emptyRow = page.getByTestId("users-empty");
        this.summary = page.getByTestId("list-summary");
        this.paginationNav = page.getByTestId("pagination");
        this.pageButtons = paginationNav.locator("button.page-link");
        this.brandText = page.locator("header .navbar-brand span");
        this.confirmDialog = page.getByTestId("confirm-dialog");
        this.confirmTitle = page.locator("#confirm-title");
        this.confirmMessage = page.getByTestId("confirm-message");
        this.confirmOkButton = page.getByTestId("confirm-ok");
        this.confirmCancelButton = page.getByTestId("confirm-cancel");
        this.confirmCloseButton = confirmDialog.locator("button.btn-close");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/admin/users");
        waitUntilLoaded();
    }

    public void navigateDirectlyAsGuest() {
        page.navigate(Config.baseUrl() + "/admin/users");
        page.waitForURL("**/admin/login**");
        page.getByTestId("login-title").waitFor();
    }

    public void waitUntilLoaded() {
        pageTitle.waitFor();
        waitForTableReady();
    }

    public void waitForTableReady() {
        page.waitForFunction("""
                () => {
                  const tbody = document.querySelector('#users-body');
                  if (!tbody) return false;
                  const rows = tbody.querySelectorAll('tr');
                  if (rows.length === 0) return false;
                  return !(rows.length === 1 && rows[0].textContent.trim() === 'Loading…');
                }
                """);
    }

    public void waitForResponseAndReload(Runnable action) {
        page.waitForResponse(
                r -> r.url().contains("/api/admin/users") && "GET".equals(r.request().method()),
                action);
        waitForTableReady();
    }

    public void search(String query) {
        waitForResponseAndReload(() -> {
            searchInput.fill(query);
            searchButton.click();
        });
    }

    public void selectStatus(String value) {
        waitForResponseAndReload(() -> statusFilter.selectOption(value));
    }

    public void resetFilters() {
        waitForResponseAndReload(resetButton::click);
    }

    public void sortByHeader(String headerText) {
        Locator button = table.locator("thead th button.sort-link").filter(new Locator.FilterOptions().setHasText(headerText));
        waitForResponseAndReload(button::click);
    }

    public void goToPage(String label) {
        Locator button = pageButtons.filter(new Locator.FilterOptions().setHasText(label)).first();
        waitForResponseAndReload(button::click);
    }

    public String selectedStatusValue() {
        return statusFilter.inputValue();
    }

    public String sortAttribute(String field) {
        return table.locator("thead th[data-sort='" + field + "']").getAttribute("aria-sort");
    }

    public List<String> headerTexts() {
        return tableHeaders.allInnerTexts().stream().map(String::trim).toList();
    }

    public int rowCount() {
        if (emptyRow.count() > 0 && emptyRow.isVisible()) {
            return 0;
        }
        return bodyRows.count();
    }

    public List<String> usernames() {
        if (rowCount() == 0) return List.of();
        return bodyRows.locator("td.user-username").allInnerTexts().stream().map(String::trim).toList();
    }

    public List<String> emails() {
        if (rowCount() == 0) return List.of();
        return bodyRows.locator("td.user-email").allInnerTexts().stream().map(String::trim).toList();
    }

    public List<String> statusTexts() {
        if (rowCount() == 0) return List.of();
        return bodyRows.locator("td.user-status .badge").allInnerTexts().stream().map(String::trim).toList();
    }

    public Locator rowForUsername(String username) {
        return bodyRows.filter(new Locator.FilterOptions()
                .setHas(page.locator("td.user-username", new Page.LocatorOptions().setHasText(username)))).first();
    }

    public String statusBadgeText(String username) {
        return rowForUsernameExact(username).locator("td.user-status .badge").innerText().trim();
    }

    public String statusBadgeClasses(String username) {
        String cls = rowForUsernameExact(username).locator("td.user-status .badge").getAttribute("class");
        return cls == null ? "" : cls;
    }

    public String actionButtonText(String username) {
        return rowForUsernameExact(username).locator("td button").innerText().trim();
    }

    public Locator rowForUsernameExact(String username) {
        int count = bodyRows.count();
        for (int i = 0; i < count; i++) {
            Locator row = bodyRows.nth(i);
            String cell = row.locator("td.user-username").innerText().trim();
            if (cell.equals(username)) {
                return row;
            }
        }
        throw new IllegalStateException("User row not visible for username: " + username);
    }

    public void clickDeactivate(String username) {
        rowForUsernameExact(username).locator("button.btn-deactivate").click();
        confirmDialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }

    public void clickActivate(String username) {
        page.waitForResponse(
                r -> r.url().contains("/api/admin/users") && "GET".equals(r.request().method()),
                () -> rowForUsernameExact(username).locator("button.btn-activate").click());
        waitForTableReady();
    }

    public boolean isConfirmDialogVisible() {
        return confirmDialog.count() > 0 && confirmDialog.isVisible();
    }

    public String confirmDialogTitle() {
        return confirmTitle.innerText().trim();
    }

    public String confirmDialogMessage() {
        return confirmMessage.innerText().trim();
    }

    public void confirmDeactivation() {
        page.waitForResponse(
                r -> r.url().contains("/api/admin/users") && "GET".equals(r.request().method()),
                () -> confirmOkButton.click());
        confirmDialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        waitForTableReady();
    }

    public boolean dismissConfirmationAndCheckDeactivateSent(String method) {
        confirmDialog.locator(".modal-content").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.waitForFunction("() => { const m = document.getElementById('confirm-dialog'); return m && m.classList.contains('show') && m.getAttribute('aria-modal') === 'true'; }");
        boolean[] deactivateSent = { false };
        var listener = (java.util.function.Consumer<com.microsoft.playwright.Request>) req -> {
            if ("PATCH".equals(req.method()) && req.url().contains("/deactivate")) {
                deactivateSent[0] = true;
            }
        };
        page.onRequest(listener);
        try {
            switch (method) {
                case "Cancel" -> confirmCancelButton.click();
                case "Close" -> confirmCloseButton.click();
                case "Escape" -> {
                    confirmTitle.click();
                    page.keyboard().press("Escape");
                }
                default -> throw new IllegalArgumentException("Unsupported dismiss method: " + method);
            }
            confirmDialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
            // Wait briefly for an unexpected PATCH /deactivate triggered inside hidden.bs.modal.
            if (!deactivateSent[0]) {
                try {
                    page.waitForRequest(
                            r -> "PATCH".equals(r.method()) && r.url().contains("/deactivate"),
                            new Page.WaitForRequestOptions().setTimeout(1500),
                            () -> {});
                    deactivateSent[0] = true;
                } catch (com.microsoft.playwright.TimeoutError expectedWhenNoBug) {
                    // Expected behavior when dismissing the modal sends no deactivate request.
                }
            }
            page.waitForLoadState(LoadState.NETWORKIDLE);
            waitForTableReady();
        } finally {
            page.offRequest(listener);
        }
        return deactivateSent[0];
    }

    public String emptyMessage() {
        return emptyRow.isVisible() ? emptyRow.innerText().trim() : "";
    }

    public String alertMessage() {
        Locator text = alertBanner.locator(".alert-text");
        return text.count() > 0 ? text.innerText().trim() : "";
    }

    public String summaryText() {
        return summary.innerText().trim();
    }

    public boolean hasPagination() {
        return pageButtons.count() > 0;
    }

    public String brandText() {
        return brandText.innerText().trim();
    }

    public boolean isUsersTableVisible() {
        return table.count() > 0 && table.isVisible();
    }
}
