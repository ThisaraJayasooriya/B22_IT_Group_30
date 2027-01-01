package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.List;

/** Client My Purchases page (SRS 7.6). */
public final class PurchasesPage {
    public record Row(long id, String plant, String quantity, String unitPrice, String total, String purchaseDate,
                      String purchasedAtUtc) {}

    private final Page page;
    private final Locator title;
    private final Locator headers;
    private final Locator body;
    private final Locator rows;
    private final Locator rowControls;
    private final Locator emptyMessage;

    public PurchasesPage(Page page) {
        this.page = page;
        this.title = page.getByTestId("page-title");
        this.headers = page.getByTestId("purchases-table").locator("thead th");
        this.body = page.locator("#purchases-body");
        this.rows = body.locator("tr[data-id]");
        this.rowControls = rows.locator("button, input, a:not(.plant-link)");
        this.emptyMessage = page.getByTestId("purchases-empty");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/client/purchases");
        title.waitFor();
        body.getByText("Loading…").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    public List<String> headings() { return headers.allInnerTexts().stream().map(String::trim).toList(); }

    public List<Row> rows() {
        return rows.all().stream().map(row -> new Row(
                Long.parseLong(row.getAttribute("data-id")),
                row.locator(".purchase-plant").innerText().trim(),
                row.locator(".purchase-quantity").innerText().trim(),
                row.locator(".purchase-unit-price").innerText().trim(),
                row.locator(".purchase-total").innerText().trim(),
                row.locator(".purchase-date").innerText().trim(),
                row.locator(".purchase-date").getAttribute("title"))).toList();
    }

    /** Anything in a row other than the plant link, such as an edit or cancel control. */
    public int rowControlCount() { return rowControls.count(); }
    public String emptyText() { return emptyMessage.isVisible() ? emptyMessage.innerText().trim() : ""; }
}
