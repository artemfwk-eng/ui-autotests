package org.example.pages;

import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class LoginPage {

    public void openFromHomePage() {
        open("https://gisp.gov.ru/mainpage/");

        $(".header-gisp-login-btn")
                .shouldBe(visible)
                .click();

        $("#kc-form-login").shouldBe(visible);
        $("#username").shouldBe(visible);
        $("#password").shouldBe(visible);
    }

    public void signIn(String login, String password) {
        $("#username").setValue(login);
        $("#password").setValue(password);
        $("#kc-login").shouldBe(enabled).click();
    }
}