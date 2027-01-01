package com.itqa.steps.ui.categories;

import com.itqa.pages.CategoriesPage;
import com.itqa.pages.CategoryFormPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.M01TestDataSupport;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import static org.junit.jupiter.api.Assertions.*;

public class CategoryUiSteps {
    private final BrowserManager session;
    private final M01TestDataSupport data;
    private CategoriesPage categoriesPage;
    private CategoryFormPage formPage;
    private String createdName;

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
