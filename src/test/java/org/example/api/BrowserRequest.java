package org.example.api;

import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class BrowserRequest {
    private BrowserRequest() { }

    /** Считывает статус запроса, который отправил интерфейс после действия пользователя. */
    public static int statusAfter(String path, Runnable action) {
        Number start = executeJavaScript("performance.setResourceTimingBufferSize(3000); return performance.now()");
        action.run();
        Number status = new WebDriverWait(getWebDriver(), Duration.ofSeconds(60))
                .withMessage("Браузер не получил ответ на " + path)
                .until(driver -> executeJavaScript("""
                        const [path, start] = arguments;
                        const result = performance.getEntriesByType('resource').find(entry => {
                          const url = new URL(entry.name);
                          return entry.startTime >= start && url.origin === location.origin && url.pathname === path;
                        });
                        return result ? result.responseStatus : null;
                        """, path, start));
        return status.intValue();
    }

    public static void assertSuccess(String path, int status) {
        assertTrue(status >= 200 && status < 300, () -> "POST " + path + " вернул HTTP " + status);
    }
}
