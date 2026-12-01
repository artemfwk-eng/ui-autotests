package org.example.tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.example.Stand;
import org.example.auth.DemoRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;

import java.time.Duration;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

@Tag("ui")
abstract class StandUiTest {
    @BeforeEach
    void startBrowser() {
        Configuration.baseUrl = Stand.origin();
        Configuration.browserSize = "1440x1000";
        Configuration.timeout = 15_000;
        Configuration.savePageSource = false;
        SelenideLogger.addListener("allure", new AllureSelenide()
                .includeSelenideSteps(false).savePageSource(false));
    }

    @AfterEach
    void stopBrowser() {
        try {
            closeWebDriver();
        } finally {
            SelenideLogger.removeListener("allure");
        }
    }

    protected void login(DemoRole role) {
        open("/goods/login");
        $("form input[type='submit'][name='login'][value='" + role.login + "']").shouldBe(visible).click();
        assertRole(role);
    }

    protected void assertRole(DemoRole role) {
        $("#gisp-header").shouldHave(attribute("data-fio-user", role.title));
        $("#gisp-header a").shouldHave(exactText(role.title + " — выйти"));
    }

    protected void openManagement() {
        $$("a").filter(visible).findBy(exactText("Управление продукцией")).click();
        $(".ant-table").shouldBe(visible, Duration.ofSeconds(30));
    }

    protected static SelenideElement tab(String title) {
        return $$("[role='tab']").filter(visible).findBy(exactText(title));
    }
}
