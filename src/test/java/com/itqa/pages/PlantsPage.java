package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.List;
import java.util.regex.Pattern;

/** Admin Plant List page (SRS 6.4.1). */
public final class PlantsPage {
    /** One table row. Price and quantity are the displayed texts. */
    public record PlantRow(String name, String category, String price, String quantity,
                           boolean low, boolean editable, boolean deletable) {}

    /** The list keeps its search, filter and sort in the query string. */
    private static final Pattern LIST_URL = Pattern.compile("/admin/plants(\\?.*)?$");

    private final Page page;
    private final Locator title;
    private final Locator alert;
    private final Locator addPlant;
    private final Locator search;
    private final Locator searchButton;
    private final Locator categoryFilter;
    private final Locator columns;
    private final Locator rows;
    private final Locator empty;
    private final Locator summary;
    private final Locator pagination;
    private final Locator activeMenuItem;
    private final Locator confirmDialog;
    private final Locator confirmOk;
    private final Locator confirmCancel;

    public PlantsPage(Page page) {
        this.page = page;
        this.title = page.getByTestId("page-title");
        this.alert = page.getByTestId("page-alert").getByRole(AriaRole.ALERT);
        this.addPlant = page.getByTestId("add-plant");
        this.search = page.getByTestId("plant-search");
        this.searchButton = page.getByTestId("plant-search-button");
        this.categoryFilter = page.getByTestId("plant-category-filter");
        this.columns = page.getByTestId("plants-table").locator("thead th");
        this.rows = page.locator("#plants-body tr[data-id]");
        this.empty = page.getByTestId("plants-empty");
        this.summary = page.getByTestId("list-summary");
        this.pagination = page.getByTestId("pagination");
        this.activeMenuItem = page.locator("#admin-menu a[aria-current='page']");
        this.confirmDialog = page.getByTestId("confirm-dialog");
        this.confirmOk = page.getByTestId("confirm-ok");
        this.confirmCancel = page.getByTestId("confirm-cancel");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/admin/plants");
        waitUntilLoaded();
    }

    public void waitUntilLoaded() {
        page.waitForURL(LIST_URL);
        title.waitFor();
        rows.or(empty).first().waitFor();
    }

    public void search(String text) {
        search.fill(text);
        andWaitForNewRows(searchButton::click);
    }

    /** Selects a main category ("All Outdoor"), a sub-category ("Herbs") or "All". Applies immediately. */
    public void filterByCategory(String label) {
        andWaitForNewRows(() -> categoryFilter.selectOption(new SelectOption().setLabel(label)));
    }

    /** Clicks the column header until it is sorted "ascending" or "descending". */
    public void sortBy(String column, String direction) {
        Locator header = columns.filter(new Locator.FilterOptions().setHasText(column));
        for (int click = 0; click < 2 && !direction.equals(header.getAttribute("aria-sort")); click++) {
            andWaitForNewRows(() -> header.getByRole(AriaRole.BUTTON).click());
        }
    }

    /** Uses a pagination control by its label: a page number, "Previous" or "Next". */
    public void goTo(String control) {
        andWaitForNewRows(() -> pagination.getByText(control, new Locator.GetByTextOptions().setExact(true)).click());
    }

    public void clickAddPlant() {
        addPlant.click();
    }

    public void clickEdit(String name) {
        row(name).locator(".btn-edit").click();
    }

    public void askToDelete(String name) {
        row(name).locator(".btn-delete").click();
        confirmDialog.waitFor();
    }

    public void cancelDelete() {
        confirmCancel.click();
        confirmDialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    public void confirmDelete() {
        andWaitForNewRows(confirmOk::click);
    }

    public boolean deleteConfirmationShown() { return confirmDialog.isVisible(); }
    public List<String> columnNames() { return trimmed(columns); }
    public String activeMenuItem() { return activeMenuItem.innerText().trim(); }
    public boolean addPlantAvailable() { return addPlant.isVisible() && addPlant.isEnabled(); }
    public List<String> plantNames() { return trimmed(rows.locator(".plant-name")); }
    public boolean emptyMessageShown() { return empty.isVisible(); }
    public String emptyMessage() { return empty.innerText().trim(); }
    public String summary() { return summary.innerText().trim(); }
    public boolean alertShown() { return alert.isVisible(); }
    public String alertMessage() { return alert.innerText().trim(); }
    public boolean alertIsSuccess() { return "success".equals(alert.getAttribute("data-type")); }

    public List<PlantRow> plants() {
        return rows.all().stream().map(PlantsPage::read).toList();
    }

    public PlantRow plant(String name) {
        return read(row(name));
    }

    private Locator row(String name) {
        return rows.filter(new Locator.FilterOptions()
                .setHas(page.getByText(name, new Page.GetByTextOptions().setExact(true))));
    }

    private static PlantRow read(Locator row) {
        return new PlantRow(
                row.locator(".plant-name").innerText().trim(),
                row.locator(".category-sub").innerText().trim(),
                row.locator(".plant-price").innerText().trim(),
                row.locator(".quantity-value").innerText().trim(),
                row.locator(".badge-low").isVisible(),
                row.locator(".btn-edit").isVisible(),
                row.locator(".btn-delete").isVisible());
    }

    private static List<String> trimmed(Locator cells) {
        return cells.allInnerTexts().stream().map(String::trim).toList();
    }

    /** The list replaces its rows after every load, so wait until the marked rows are gone. */
    private void andWaitForNewRows(Runnable action) {
        page.evaluate("() => document.querySelectorAll('#plants-body tr').forEach(r => r.dataset.old = 'true')");
        action.run();
        page.waitForFunction("() => document.querySelector('#plants-body tr')"
                + " && !document.querySelector('#plants-body tr[data-old]')");
    }
}
