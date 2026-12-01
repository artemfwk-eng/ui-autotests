package org.example.tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Allure;
import io.qameta.allure.selenide.AllureSelenide;
import org.example.pages.LoginPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.time.Duration;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlStartingWith;

@Tag("legacy-sso")
class BrowserCheckTest {

    @BeforeEach
    void setUp() {
        Configuration.browser = "chrome";
        Configuration.browserSize = "1440x1000";
        Configuration.timeout = 15_000;

        SelenideLogger.addListener(
                "allure",
                new AllureSelenide()
                        .includeSelenideSteps(false)
                        .savePageSource(false)
        );
    }

    @Test
    @DisplayName("Вход в ГИСП по логину и паролю")
    void shouldSignIn() {
        String login = requiredEnv("GISP_LOGIN");
        String password = requiredEnv("GISP_PASSWORD");

        LoginPage page = new LoginPage();

        Allure.step("Открыть форму входа", () -> {
            page.openFromHomePage();
        });

        Allure.step("Войти с данными тестового пользователя", () -> {
            page.signIn(login, password);
        });

        Allure.step("Проверить главную страницу и имя пользователя", () -> {
            webdriver().shouldHave(
                    urlStartingWith("https://gisp.gov.ru/mainpage/"),
                    Duration.ofSeconds(60)
            );

            $(".header-gisp-user-info__name")
                    .shouldBe(visible, Duration.ofSeconds(30))
                    .shouldNotHave(exactText(""));
        });
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
        SelenideLogger.removeListener("allure");
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Не задана переменная окружения " + name
            );
        }

        return value;
    }
}
