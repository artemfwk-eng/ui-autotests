package org.example.pages.product;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.Keys;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$$;

final class ProductControls {
    private ProductControls() { }

    static SelenideElement button(String caption) {
        return $$("button").filter(visible).findBy(exactText(caption));
    }

    static void selectCheckbox(SelenideElement input) {
        if (!input.should(exist).isSelected()) {
            input.closest("label").shouldBe(visible).click();
        }
        input.shouldBe(checked);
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
