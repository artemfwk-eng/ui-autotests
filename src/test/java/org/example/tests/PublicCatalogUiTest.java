package org.example.tests;

import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.WebDriverConditions.url;

class PublicCatalogUiTest extends StandUiTest {
    @Test
    @DisplayName("Посетитель видит пустую выдачу, находит опубликованную позицию и открывает её карточку")
    void guestCanFindProductAndReadDetails() {
        open("/goods/");
        $("#gisp-header a").shouldHave(exactText("Войти"));
        SelenideElement sample = $$("a.product-link").filter(visible).first().shouldBe(visible);
        String title = sample.getText().strip();
        String href = sample.getDomAttribute("href");
        String detailUrl = sample.getAttribute("href");

        search("QA" + UUID.randomUUID().toString().replace("-", ""));
        $(".products__count-value").shouldHave(exactText("0 товаров"));
        $$("a.product-link").filter(visible).shouldHave(size(0));

        search(title);
        $$("a.product-link[href='" + href + "']").filter(visible).first()
                .shouldHave(exactText(title)).click();
        webdriver().shouldHave(url(detailUrl));
        $(".product-detail__product-name").shouldHave(exactText(title));
        $$(".ant-tabs-tab").filter(visible).findBy(exactText("Технические характеристики")).shouldBe(visible);
    }

    private void search(String text) {
        $("input[aria-label='Поиск продукции']").setValue(text);
        $$("button").filter(visible).findBy(exactText("Найти")).click();
    }
}
