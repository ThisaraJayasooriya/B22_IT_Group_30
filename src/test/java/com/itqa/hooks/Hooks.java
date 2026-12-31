package com.itqa.hooks;

import com.itqa.utils.BrowserManager;
import io.cucumber.java.*;

public final class Hooks {
    private final BrowserManager session;
    public Hooks(BrowserManager session) { this.session = session; }

    @Before("@ui")
    public void open() { session.start(); }

    @After("@ui")
    public void finish(Scenario scenario) {
        try {
            if (scenario.isFailed() && session.hasPage()) {
                scenario.attach(session.page().screenshot(), "image/png", "Failure");
            }
        } catch (RuntimeException e) {
            scenario.log("Could not capture screenshot: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
