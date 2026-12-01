package org.example.pages.product;

import com.codeborne.selenide.SelenideElement;
import org.example.api.BrowserRequest;
import org.example.auth.DemoRole;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
import static org.example.pages.product.ProductControls.button;
import static org.example.pages.product.ProductControls.selectCheckbox;

public class ModerationProducts {
    private static final String ACTIONS = "/mapm/api/product-form/list/";
    public static final String PUBLISH = ACTIONS + "publish";
    public static final String WITHDRAW = ACTIONS + "mark-outdated";

    public void takeApplication(TestProduct product, boolean withdrawal) {
        SelenideElement row = find("Заявки", product);
        if (withdrawal) {
            row.shouldHave(text("Запрос снятия с публикации"));
        }
        selectCheckbox(row.$("input[type='checkbox']"));
        $$("tbody tr:has(a.product-link) input[type='checkbox']:checked").shouldHave(size(1));
        $$("span,div").filter(visible).findBy(exactText("Выбран 1 продукт")).shouldBe(visible);
        String path = ACTIONS + "moderate";
        int status = BrowserRequest.statusAfter(path, () -> button("Взять на модерацию").shouldBe(enabled).click());
        BrowserRequest.assertSuccess(path, status);
        row.shouldNotBe(visible);
    }

    public int reviewAndPublish(TestProduct product, String approved) {
        SelenideElement card = openDraft(product, DemoRole.MODERATOR);
        card.$("#options").shouldHave(value(CompanyProducts.DESCRIPTION)).setValue(approved).pressTab();
        tool(card, "Сохранить").click();
        card.shouldNotBe(visible);
        card = openDraft(product, DemoRole.MODERATOR);
        card.$("#options").shouldHave(value(approved));
        SelenideElement publish = tool(card, "Опубликовать");
        return BrowserRequest.statusAfter(PUBLISH, publish::click);
    }

    public int withdraw(TestProduct product) {
        SelenideElement card = openDraft(product, DemoRole.SUPER_MODERATOR);
        tool(card, "Снять с публикации").click();
        SelenideElement reason = $$("nz-modal-container").filter(visible).findBy(text("Причина снятия с публикации"));
        reason.$("textarea").setValue("Завершена проверка тестовой карточки QA " + product.id());
        return BrowserRequest.statusAfter(WITHDRAW, () -> reason.$$("button").findBy(exactText("Снять"))
                .shouldBe(enabled).click());
    }

    public void assertArchived(TestProduct product) {
        open("/goods/moderation/#/new");
        find("Снято с публикации", product).shouldHave(text("Снято с публикации"));
    }

    private SelenideElement openDraft(TestProduct product, DemoRole owner) {
        SelenideElement row = find("Черновики", product);
        row.shouldHave(text(owner.title));
        row.$$("a.product-link").findBy(exactText(product.name())).click();
        SelenideElement card = $(".product-card-modal-wrap").shouldBe(visible);
        card.$("#product-description-name").shouldHave(value(product.name()));
        card.shouldHave(text("Черновик")).shouldHave(text(owner.title));
        return card;
    }

    private SelenideElement tool(SelenideElement card, String caption) {
        return card.$("[nz-tooltip='" + caption + "'] button")
                .shouldBe(visible, enabled).shouldNotHave(cssClass("not-active"));
    }

    private SelenideElement find(String section, TestProduct product) {
        applyIdFilter(section, product.id());
        SelenideElement single = $$(".total-section").filter(visible).findBy(exactText("1 — 1 из 1"));
        SelenideElement row = $$("tbody tr.ant-table-row").filter(visible).findBy(text(product.name()));
        var collapsed = $$("button.product-group-header__toggle[aria-label='Развернуть']").filter(visible);
        // После подписания запрос появляется асинхронно. Обновляем выдачу, если таблица уже вернула пустой результат.
        new WebDriverWait(getWebDriver(), Duration.ofSeconds(75)).pollingEvery(Duration.ofSeconds(2))
                .withMessage("Не найдена карточка " + product.id() + " на вкладке «" + section + "»")
                .until(driver -> {
                    if (single.is(visible)) {
                        if (row.is(visible)) return true;
                        if (collapsed.size() == 1) collapsed.first().click();
                    } else if ($$("tbody td").filter(visible).findBy(exactText("Нет позиций")).is(visible)) {
                        refresh();
                        applyIdFilter(section, product.id());
                    }
                    return false;
                });
        row.$$("a.product-link").findBy(exactText(Long.toString(product.id()))).shouldBe(visible);
        row.$$("a.product-link").findBy(exactText(product.name())).shouldBe(visible);
        return row;
    }

    private void applyIdFilter(String section, long id) {
        SelenideElement tab = $$("[role='tab']").filter(visible).findBy(exactText(section)).shouldBe(visible);
        if (!tab.has(attribute("aria-selected", "true"))) {
            tab.click();
        }
        tab.shouldHave(attribute("aria-selected", "true"));
        SelenideElement input = $$("input[aria-label='ID продуктов']").filter(visible).first().shouldBe(visible);
        if (!input.has(value(Long.toString(id)))) {
            input.setValue(Long.toString(id)).pressEnter();
        }
    }
}
