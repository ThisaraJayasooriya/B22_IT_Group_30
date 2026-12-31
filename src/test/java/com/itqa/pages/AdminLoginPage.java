package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.*;

public final class AdminLoginPage {
    private final Page page;
    private final Locator title;
    private final Locator submit;
    public AdminLoginPage(Page page) {
        this.page = page;
        title = page.getByTestId("login-title");
        submit = page.getByTestId("login-submit");
    }
    public void open() {
        page.navigate(Config.baseUrl() + "/admin");
        title.waitFor();
    }
    public String heading() { return title.innerText(); }
    public boolean loginAvailable() { return submit.isVisible() && submit.isEnabled(); }
}
