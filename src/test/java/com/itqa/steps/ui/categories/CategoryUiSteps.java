package com.itqa.steps.ui.categories;

import com.itqa.pages.CategoriesPage;
import com.itqa.pages.CategoryFormPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.M01TestDataSupport;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class CategoryUiSteps {
    private final BrowserManager session;
    private final M01TestDataSupport data;
    private CategoriesPage categoriesPage;
    private CategoryFormPage formPage;
    private String createdName;
    private String updatedName;
    private String firstParentName;
    private String secondParentName;
    private String sharedSubName;
    private Long firstParentId;
    private Long sharedSubId;

    public CategoryUiSteps(BrowserManager session, M01TestDataSupport data) {
        this.session = session;
        this.data = data;
    }

    private CategoriesPage categories() {
        if (categoriesPage == null) {
            categoriesPage = new CategoriesPage(session.page());
        }
        return categoriesPage;
    }

    private CategoryFormPage form() {
        if (formPage == null) {
            formPage = new CategoryFormPage(session.page());
        }
        return formPage;
    }

    @Given("two main categories exist with a sub-category under the first parent")
    public void twoMainCategoriesWithSubUnderFirst() {
        firstParentName = data.uniqueCategoryName("In");
        secondParentName = data.uniqueCategoryName("Ou");
        sharedSubName = data.uniqueCategoryName("Fn");
        firstParentId = data.createMainCategory(firstParentName);
        data.createMainCategory(secondParentName);
        sharedSubId = data.createSubCategory(sharedSubName, firstParentId);
    }

    @Given("a single unused main category exists with unique prefix {string}")
    public void singleUnusedMainCategory(String prefix) {
        firstParentName = data.uniqueCategoryName(prefix);
        firstParentId = data.createMainCategory(firstParentName);
    }

    @When("I edit the category name to a new unique prefix {string} and click Cancel")
    public void editCategoryAndCancel(String newPrefix) {
        updatedName = data.uniqueCategoryName(newPrefix);
        form().openEdit(firstParentId);
        form().fillName(updatedName);
        form().clickCancel();
        categories().waitUntilLoaded();
    }

    @Then("the original category name should remain unchanged in the list")
    public void verifyOriginalNameUnchanged() {
        categories().search(firstParentName);
        assertTrue(categories().hasCategoryNamed(firstParentName),
                "Expected original name '" + firstParentName + "' to remain after Cancel");
    }

    @When("I edit the category name to the new name and click Save")
    public void editCategoryAndSave() {
        form().openEdit(firstParentId);
        form().fillName(updatedName);
        form().clickSave();
        categories().waitUntilLoaded();
    }

    @Then("the updated category name should appear in the list")
    public void verifyUpdatedNameInList() {
        categories().search(updatedName);
        assertTrue(categories().hasCategoryNamed(updatedName),
                "Expected updated name '" + updatedName + "' in list");
    }

    @Given("a sub-category exists with {int} assigned plants")
    public void subCategoryWithAssignedPlants(int plantCount) {
        firstParentName = data.uniqueCategoryName("Mn");
        sharedSubName = data.uniqueCategoryName("Fn");
        firstParentId = data.createMainCategory(firstParentName);
        sharedSubId = data.createSubCategory(sharedSubName, firstParentId);
        long tag = System.nanoTime() % 10000;
        for (int i = 1; i <= plantCount; i++) {
            data.createPlant("Plt" + tag + "_" + i, sharedSubId, 10.00 + i, 5);
        }
    }

    @When("I attempt to delete the sub-category from the Categories UI and confirm")
    public void attemptDeleteSubCategoryAndConfirm() {
        categories().open();
        categories().search(sharedSubName);
        categories().clickDeleteAndConfirm(sharedSubName);
    }

    @Then("the categories page should display alert {string}")
    public void verifyCategoriesPageAlert(String expectedAlert) {
        assertTrue(categories().alertText().contains(expectedAlert),
                "Expected alert containing '" + expectedAlert + "' but got: " + categories().alertText());
    }

    @When("I click Delete on the unused category and cancel the confirmation dialog")
    public void deleteUnusedCategoryAndCancel() {
        categories().open();
        categories().search(firstParentName);
        categories().clickDeleteAndCancel(firstParentName);
    }

    @Then("the unused category should still be visible in the list")
    public void verifyUnusedCategoryStillVisible() {
        assertTrue(categories().hasCategoryNamed(firstParentName),
                "Expected category '" + firstParentName + "' to remain after canceling delete");
    }

    @When("I click Delete on the unused category and confirm the deletion")
    public void deleteUnusedCategoryAndConfirm() {
        categories().clickDeleteAndConfirm(firstParentName);
        data.untrackCategory(firstParentId);
    }

    @Then("the unused category should be removed from the list")
    public void verifyUnusedCategoryRemoved() {
        assertFalse(categories().hasCategoryNamed(firstParentName),
                "Expected category '" + firstParentName + "' to be removed after confirming delete");
    }

    @When("I search for the category using an uppercase partial name on the Categories page")
    public void searchUsingUppercasePartialName() {
        categories().open();
        String partial = firstParentName.substring(0, Math.min(5, firstParentName.length())).toUpperCase();
        categories().search(partial);
    }

    @Then("the matching category should appear in the filtered list")
    public void verifyMatchingCategoryInFilteredList() {
        assertTrue(categories().hasCategoryNamed(firstParentName),
                "Expected category '" + firstParentName + "' in search results");
    }

    @When("I search for {string} on the Categories page")
    public void searchExactTermOnCategoriesPage(String term) {
        if (!"/admin/categories".equals(categories().currentPath())) {
            categories().open();
        }
        categories().search(term);
    }

    @Then("the Categories table should display empty state {string}")
    public void verifyEmptyStateMessage(String expectedMessage) {
        assertTrue(categories().isEmptyStateVisible());
        assertEquals(expectedMessage, categories().emptyStateText());
    }

    @Given("more than 10 categories exist including a main category with a sub-category")
    public void moreThanTenCategoriesExist() {
        firstParentName = data.uniqueCategoryName("In");
        sharedSubName = data.uniqueCategoryName("Fn");
        firstParentId = data.createMainCategory(firstParentName);
        sharedSubId = data.createSubCategory(sharedSubName, firstParentId);
        int total = data.categoryApi().list(Map.of("page", 1, "size", 1)).jsonPath().getInt("data.totalElements");
        for (int i = total; i < 11; i++) {
            data.createMainCategory(data.uniqueCategoryName("Pg"));
        }
    }

    @When("I open the Categories list page")
    public void openCategoriesListPage() {
        categories().open();
    }

    @Then("the Categories table should display 10 rows sorted by ID ascending")
    public void verifyDefaultPaginationAndIdSort() {
        assertEquals(10, categories().dataRowCount());
        List<Integer> ids = categories().visibleIds();
        for (int i = 1; i < ids.size(); i++) {
            assertTrue(ids.get(i - 1) <= ids.get(i), "Expected IDs sorted ascending: " + ids);
        }
    }

    @When("I sort the Categories table by Parent ascending")
    public void sortByParentAscending() {
        categories().clickSortBy("parent");
    }

    @Then("main categories should appear first in the sorted list")
    public void verifyMainCategoriesFirst() {
        List<String> parents = categories().visibleParentCells();
        assertFalse(parents.isEmpty());
        assertEquals("—", parents.get(0), "Expected main category first when sorting Parent asc: " + parents);
    }

    @When("I sort the Categories table by Parent descending")
    public void sortByParentDescending() {
        categories().clickSortBy("parent");
    }

    @Then("sub-categories should appear before main categories in the sorted list")
    public void verifySubCategoriesFirst() {
        List<String> parents = categories().visibleParentCells();
        assertFalse(parents.isEmpty());
        assertNotEquals("—", parents.get(0), "Expected sub-category first when sorting Parent desc: " + parents);
    }

    @When("I filter the Categories list by the created main category")
    public void filterByCreatedMainCategory() {
        categories().selectParentFilterByLabel(firstParentName);
    }

    @Then("only sub-categories of the created main category should be displayed")
    public void verifyFilteredByParent() {
        assertTrue(categories().hasCategoryNamed(sharedSubName));
        List<String> parents = categories().visibleParentCells();
        assertFalse(parents.isEmpty());
        for (String parent : parents) {
            assertEquals(firstParentName, parent);
        }
    }

    @When("I search for the unique category so exactly 1 record is returned")
    public void searchUniqueCategoryForSingleResult() {
        categories().open();
        categories().search(firstParentName);
    }

    @Then("the Categories table footer summary should display {string}")
    public void verifyCategoriesFooterSummary(String expectedSummary) {
        assertEquals(expectedSummary, categories().summaryText(),
                "Expected footer summary '" + expectedSummary + "' but got: " + categories().summaryText());
    }

    @When("I delete the unused main category from the Categories page without reloading")
    public void deleteUnusedMainCategoryWithoutReload() {
        categories().open();
        categories().search(firstParentName);
        categories().clickDeleteAndConfirm(firstParentName);
        data.untrackCategory(firstParentId);
    }

    @Then("the deleted main category should be removed from the Parent category filter dropdown")
    public void verifyDeletedMainRemovedFromParentFilter() {
        List<String> options = categories().parentFilterOptions();
        assertFalse(options.contains(firstParentName),
                "Expected deleted main category '" + firstParentName + "' to be removed from Parent filter dropdown, but found: " + options);
    }

    @When("I click Reset on the Categories page")
    public void clickResetOnCategoriesPage() {
        categories().clickReset();
    }

    @Then("the Categories search input field should be empty")
    public void verifySearchInputEmpty() {
        assertEquals("", categories().searchInputValue(),
                "Expected Reset button to clear search input field, but value remained: " + categories().searchInputValue());
    }

    @When("I navigate to the Edit Category page for non-existent ID {long}")
    public void openEditNonExistentId(long id) {
        form().openEditNonExistent(id);
    }

    @Then("the Edit Category page should display {string}")
    public void verifyCategoryNotFoundText(String expectedText) {
        assertEquals(expectedText, form().notFoundText());
    }

    @When("I open the Edit Category page for the first main category")
    public void openEditForFirstMainCategory() {
        form().openEdit(firstParentId);
    }

    @Then("the Parent Category dropdown should include the other main category and exclude self and sub-categories")
    public void verifyParentDropdownExcludesSelfAndSubs() {
        List<String> options = form().parentOptions();
        assertTrue(options.contains(secondParentName), "Expected other main category in dropdown: " + options);
        assertFalse(options.contains(firstParentName), "Expected self to be excluded from dropdown: " + options);
        assertFalse(options.contains(sharedSubName), "Expected sub-category to be excluded from dropdown: " + options);
    }

    @When("I create a sub-category with the same name under the second parent via Admin UI")
    public void createIdenticalSubUnderSecondParent() {
        form().openAdd();
        form().fillName(sharedSubName);
        form().selectParentByLabel(secondParentName);
        form().clickSave();
        categories().waitUntilLoaded();
        // Track newly created sub-category for cleanup
        var res = data.categoryApi().list(Map.of("search", sharedSubName, "page", 1, "size", 100));
        List<Map<String, Object>> items = res.jsonPath().getList("data.content");
        if (items != null) {
            for (Map<String, Object> item : items) {
                if (sharedSubName.equals(item.get("name"))) {
                    data.trackCategory(((Number) item.get("id")).longValue());
                }
            }
        }
    }

    @Then("both sub-categories with the same name should coexist under their respective parents")
    public void verifyCoexistingSubCategories() {
        categories().search(sharedSubName);
        List<String> parents = categories().visibleParentCells();
        assertTrue(parents.contains(firstParentName), "Expected parent '" + firstParentName + "' in " + parents);
        assertTrue(parents.contains(secondParentName), "Expected parent '" + secondParentName + "' in " + parents);
    }

    @When("I create a boundary category of length {int} via Admin UI using sample {string}")
    public void createBoundaryCategory(int length, String sample) {
        String candidate = sample;
        if (data.findCategoryIdByExactName(candidate) != null) {
            String digits = String.valueOf(Math.abs(System.nanoTime() % 1000000));
            String base = "B" + digits + "abcdefghij";
            candidate = base.substring(0, length);
        }
        assertEquals(length, candidate.length());
        createdName = candidate;
        form().openAdd();
        form().fillName(createdName);
        form().clearParent();
        form().clickSave();
        categories().waitUntilLoaded();
        data.trackCategory(data.findCategoryIdByExactName(createdName));
    }

    @When("I submit the Add Category form with name {string}")
    public void submitAddCategoryWithRawName(String rawName) {
        form().openAdd();
        form().fillName(rawName);
        form().clickSave();
    }

    @Then("the category name validation error should be {string}")
    public void verifyCategoryNameValidationError(String expectedError) {
        assertEquals(expectedError, form().nameErrorText());
    }

    @When("I create a new main category via Admin UI with unique prefix {string}")
    public void createMainCategoryViaUi(String prefix) {
        createdName = data.uniqueCategoryName(prefix);
        form().openAdd();
        form().fillName(createdName);
        form().clearParent();
        form().clickSave();
        categories().waitUntilLoaded();
        Long id = data.findCategoryIdByExactName(createdName);
        data.trackCategory(id);
    }

    @Then("I should be redirected to the categories list with success alert {string}")
    public void verifyCategoriesRedirectAndAlert(String expectedAlert) {
        assertEquals("/admin/categories", categories().currentPath());
        assertTrue(categories().alertText().contains(expectedAlert),
                "Expected alert containing '" + expectedAlert + "' but got: " + categories().alertText());
    }

    @Then("the created category should appear in the categories search results as a main category")
    public void verifyCreatedMainCategoryInList() {
        categories().search(createdName);
        assertTrue(categories().hasCategoryNamed(createdName),
                "Expected category '" + createdName + "' in list");
        assertTrue(categories().visibleParentCells().contains("—"),
                "Expected main category parent cell to be '—' but got: " + categories().visibleParentCells());
    }
}
