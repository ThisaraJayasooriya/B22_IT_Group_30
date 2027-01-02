package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.List;

/** Admin Sales list (SRS 6.5.1). */
public final class SalesPage {
    public record Row(long id, String plant, String quantity, String total, String soldDate, String soldAtUtc,
                      String customer) {}

    private static final String STALE = "data-stale";
    private final Page page;
    private final Locator title;
    private final Locator headers;
    private final Locator body;
    private final Locator rows;
    private final Locator search;
    private final Locator soldFrom;
    private final Locator soldTo;
    private final Locator searchButton;
    private final Locator alert;
    private final Locator emptyMessage;
    private final Locator pagination;
    private final Locator confirmDialog;
    private final Locator confirmMessage;
    private final Locator confirmOk;
    private final Locator confirmCancel;

    public SalesPage(Page page) {
        this.page = page;
        this.title = page.getByTestId("page-title");
        this.headers = page.getByTestId("sales-table").locator("thead th");
        this.body = page.locator("#sales-body");
        this.rows = body.locator("tr[data-id]");
        this.search = page.getByTestId("sale-search");
        this.soldFrom = page.getByTestId("sale-sold-from");
        this.soldTo = page.getByTestId("sale-sold-to");
        this.searchButton = page.getByTestId("sale-search-button");
        this.alert = page.getByTestId("page-alert").locator(".alert-text");
        this.emptyMessage = page.getByTestId("sales-empty");
        this.pagination = page.getByTestId("pagination");
        this.confirmDialog = page.getByTestId("confirm-dialog");
        this.confirmMessage = page.getByTestId("confirm-message");
        this.confirmOk = page.getByTestId("confirm-ok");
        this.confirmCancel = page.getByTestId("confirm-cancel");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/admin/sales");
        waitUntilLoaded();
    }

    public void waitUntilLoaded() {
        title.waitFor();
        body.getByText("Loading…").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    /** The page replaces every table row on each load, so wait for the marked old row to go. */
    private void reload(Runnable action) {
        body.evaluate("(b, name) => b.firstElementChild.setAttribute(name, '')", STALE);
        action.run();
        body.locator("tr[" + STALE + "]").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    public void searchFor(String text) {
        search.fill(text);
        reload(searchButton::click);
    }

    public void filterBySoldDate(String from, String to) {
        soldFrom.fill(from);
        soldTo.fill(to);
        reload(searchButton::click);
    }

    public void sortBy(String column) {
        Locator button = headers.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(column).setExact(true));
        reload(button::click);
    }

    public void goToPage(int number) {
        Locator button = pagination.getByLabel("Page " + number, new Locator.GetByLabelOptions().setExact(true));
        reload(button::click);
    }

    public void requestDelete(long id) {
        body.locator("tr[data-id='" + id + "'] .btn-delete").click();
        confirmDialog.waitFor();
    }

    public void confirmDelete() { reload(confirmOk::click); }

    public void cancelDelete() {
        confirmCancel.click();
        confirmDialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    public List<String> headings() { return headers.allInnerTexts().stream().map(String::trim).toList(); }

    public List<Row> rows() {
        return rows.all().stream().map(row -> new Row(
                Long.parseLong(row.getAttribute("data-id")),
                row.locator(".sale-plant").innerText().trim(),
                row.locator(".sale-quantity").innerText().trim(),
                row.locator(".sale-total").innerText().trim(),
                row.locator(".sale-date").innerText().trim(),
                row.locator(".sale-date").getAttribute("title"),
                row.locator(".sale-customer").innerText().trim())).toList();
    }

    public String confirmationText() { return confirmMessage.innerText().trim(); }
    public boolean hasAlert() { return alert.count() > 0; }
    public String alertText() { return hasAlert() ? alert.innerText().trim() : ""; }
    public boolean showsNoSalesFound() { return emptyMessage.isVisible(); }
    public String tableText() { return body.innerText().trim(); }
}
