package com.itqa.base;

import com.itqa.utils.BrowserManager;
import org.junit.jupiter.api.*;

public abstract class BaseUiTest {
    protected final BrowserManager session = new BrowserManager();
    @BeforeEach void openBrowser() { session.start(); }
    @AfterEach void closeBrowser() { session.close(); }
}
