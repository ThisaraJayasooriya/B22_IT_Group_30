package com.itqa.utils;

import com.itqa.config.Config;
import com.microsoft.playwright.*;
import java.nio.file.Path;

public final class BrowserManager implements AutoCloseable {
    private Playwright engine;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    public void start() {
        engine = Playwright.create();
        BrowserType type = switch (Config.get("browser")) {
            case "chromium" -> engine.chromium();
            case "firefox" -> engine.firefox();
            case "webkit" -> engine.webkit();
            default -> throw new IllegalArgumentException("Unknown browser");
        };
        var options = new BrowserType.LaunchOptions()
                .setHeadless(Boolean.parseBoolean(Config.get("headless")));
        String slowMo = System.getProperty("slowMo");
        if (slowMo != null && !slowMo.isBlank()) {
            options.setSlowMo(Double.parseDouble(slowMo));
        }
        String path = System.getProperty("browser.path");
        if (path != null) options.setExecutablePath(Path.of(path));
        browser = type.launch(options);
        context = browser.newContext();
        context.setDefaultTimeout(Config.timeoutMs());
        page = context.newPage();
    }
    public Page page() {
        if (page == null) throw new IllegalStateException("UI scenario needs @ui");
        return page;
    }
    public boolean hasPage() { return page != null && !page.isClosed(); }
    public void close() {
        try {
            if (context != null) context.close();
        } finally {
            try { if (browser != null) browser.close(); }
            finally { if (engine != null) engine.close(); }
        }
    }
}
