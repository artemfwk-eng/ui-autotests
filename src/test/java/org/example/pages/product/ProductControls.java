package org.example.pages.product;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;

final class ProductControls {
    private ProductControls() { }

    static SelenideElement button(String caption) {
        return $$("button").filter(visible).findBy(exactText(caption));
    }

    static void selectCheckbox(SelenideElement input) {
        new WebDriverWait(getWebDriver(), Duration.ofSeconds(15))
                .withMessage("Флажок не сохранил выделение после обновления интерфейса")
                .until(driver -> {
                    if (input.should(exist).isSelected()) return true;
                    input.closest("label").shouldBe(visible).click();
                    return false;
                });
    }

    static void choose(SelenideElement select, String label) {
        $$(".cdk-overlay-pane nz-option-item").filter(visible).shouldHave(size(0));
        select.click();
        $$(".cdk-overlay-pane nz-option-item").filter(visible).first().shouldBe(visible);
        SelenideElement input = select.$("input");
        input.setValue(label);
        $$("nz-option-item").filter(visible).findBy(text(label)).shouldBe(visible);
        input.pressEnter();
        select.$(".ant-select-selection-item").shouldHave(text(label));
        if (select.has(cssClass("ant-select-open"))) {
            input.sendKeys(Keys.ESCAPE);
        }
    }
}
