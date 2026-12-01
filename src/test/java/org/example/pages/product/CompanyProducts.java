package org.example.pages.product;

import com.codeborne.selenide.SelenideElement;
import org.example.api.BrowserRequest;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
import static org.example.pages.product.ProductControls.button;
import static org.example.pages.product.ProductControls.choose;
import static org.example.pages.product.ProductControls.selectCheckbox;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CompanyProducts {
    public static final String DESCRIPTION = "Контрольный образец для проверки каталога продукции.";
    private static final String DOCUMENT = "ТУ 20.30.11-001-00000000-2026";
    private static final Duration OPERATION = Duration.ofSeconds(90);
    private final ProductCharacteristics characteristics = new ProductCharacteristics();

    public TestProduct create() {
        String suffix = UUID.randomUUID().toString().substring(0, 13);
        String name = "Контрольная продукция QA " + suffix;
        String english = "QA catalog product " + suffix;
        $$("a,button").filter(visible).findBy(exactText("Добавить продукцию")).click();
        $("#product-description-name").shouldBe(visible).setValue(name);
        Matcher match = Pattern.compile("[?&]product_id=(\\d+)").matcher(getWebDriver().getCurrentUrl());
        assertTrue(match.find(), "В адресе созданной карточки отсутствует ID");
        TestProduct product = new TestProduct(Long.parseLong(match.group(1)), name);
        System.out.printf("Создана тестовая карточка ID=%d, наименование=%s%n", product.id(), product.name());

        $$("nz-auto-option").filter(visible).findBy(exactText(name)).click();
        SelenideElement template = $$("nz-modal-container").filter(visible).findBy(text("Выбор шаблона"));
        template.$("#selectOkpd2").click();
        $$("nz-option-item").filter(visible).findBy(text("01.11.11.110.")).click();
        template.$$("button").findBy(exactText("Продолжить")).shouldBe(enabled).click();

        $("#nameEng").shouldBe(visible).setValue(english);
        $("#options").setValue(DESCRIPTION);
        choose($("#measure"), "Штука");
        choose($("nz-select[formcontrolname='tnved_ids']"), "3208 10 900 0");
        choose($("label[for='industry_ids']").closest(".form-group").$("nz-select"),
                "Сельскохозяйственное машиностроение");
        SelenideElement address = $("#industryArea");
        if (!address.$(".ant-select-selection-item").exists()) {
            $$(".cdk-overlay-pane nz-option-item").filter(visible).shouldHave(size(0));
            address.click();
            $$(".cdk-overlay-pane nz-option-item").filter(visible).first().shouldBe(visible);
            address.$("input").pressEnter();
        }
        address.$(".ant-select-selection-item").shouldBe(visible);
        $(".product-photos-form-group input[type='file']").uploadFromClasspath("images/catalog-smoke.png");
        $(".product-photos-form-group .ant-upload-list-item-done").shouldHave(text("catalog-smoke.png"));
        characteristics.fill();
        $$("[role='tab']").filter(visible).findBy(exactText("Сведения о стандартизации")).click();
        $("#productDocumentName").setValue(DOCUMENT).pressTab();
        button("Сохранить").shouldBe(enabled).click();
        row(product).shouldHave(text("Новая"));

        open("/goods/product-form/?product_id=" + product.id());
        $("#product-description-name").shouldHave(value(name));
        $("#nameEng").shouldHave(value(english));
        $("#options").shouldHave(value(DESCRIPTION));
        $(".product-photos-form-group .ant-upload-list-item-done").shouldHave(text("catalog-smoke.png"));
        characteristics.assertSaved();
        $$("[role='tab']").filter(visible).findBy(exactText("Сведения о стандартизации")).click();
        $("#productDocumentName").shouldHave(value(DOCUMENT));
        open("/goods/moderation/#/new");
        return product;
    }

    public void verifyAndSubmit(TestProduct product) {
        filterById(product);
        SelenideElement selected = row(product);
        $$("tbody input[type='checkbox']:checked").shouldHave(size(0));
        selectCheckbox(selected.$("input[type='checkbox']"));
        assertOnlySelected(selected);

        button("Подписать ЭП").click();
        SelenideElement signing = $$("nz-modal-container").filter(visible).findBy(text("Подписание реестра"));
        signing.shouldHave(text("Нет позиций, готовых к подписанию")).shouldHave(text(product.name()));
        selectCheckbox(signing.$("#sign-offers-agreement"));
        signing.$$("button").findBy(exactText("Продолжить")).shouldBe(disabled);
        signing.$$("button").findBy(exactText("Отменить")).click();
        signing.shouldNotBe(visible);

        assertOnlySelected(selected);
        String check = "/mapm/api/product-form/list/check";
        BrowserRequest.assertSuccess(check, BrowserRequest.statusAfter(check, () -> button("Проверить").shouldBe(enabled).click()));
        selected.shouldHave(text("Проверено"), OPERATION);
        signSelected(product, false);
        new WebDriverWait(getWebDriver(), OPERATION).pollingEvery(Duration.ofSeconds(3)).until(driver -> {
            refresh();
            filterById(product);
            return row(product).$("td.status-cell").has(exactText("Заявка"));
        });
    }

    public void requestWithdrawal(TestProduct product) {
        filterById(product);
        SelenideElement selected = row(product);
        selected.$("td.status-cell").shouldHave(exactText("В каталоге"));
        selectCheckbox(selected.$("input[type='checkbox']"));
        assertOnlySelected(selected);
        button("Запросить снятие с публикации").shouldBe(enabled).click();
        selected.shouldHave(text("Снятие с публикации — ожидает подписи"));
        // После обновления очереди выделение сбрасывается. Пустой выбор может включить продукцию всего предприятия.
        selectCheckbox(selected.$("input[type='checkbox']"));
        signSelected(product, true);
    }

    private void signSelected(TestProduct product, boolean withdrawal) {
        assertOnlySelected(row(product));
        button("Подписать ЭП").click();
        SelenideElement dialog = $$("nz-modal-container").filter(visible).findBy(text("Подписание реестра"));
        dialog.shouldHave(text("В отчетную форму будет включено позиций: 1."), OPERATION);
        String requests = "Также будут подписаны запросы на снятие с публикации";
        if (withdrawal) {
            dialog.shouldHave(text(requests + ": 1."));
            dialog.$$("li").findBy(text(product.name())).shouldHave(text("ID " + product.id()));
        } else {
            dialog.shouldNotHave(text(requests));
        }
        selectCheckbox(dialog.$("#sign-offers-agreement"));
        dialog.$$("button").findBy(exactText("Продолжить")).shouldBe(enabled).click();
        dialog.shouldHave(text("Включен режим эмуляции ЭЦП"));
        dialog.$("#certificate").click();
        $$("nz-option-item").filter(visible).findBy(exactText("Тестовый сертификат (эмуляция ЭЦП)")).click();
        dialog.$$("button").findBy(exactText("Подписать")).shouldBe(enabled).click();
        button("Отправить").shouldBe(visible, OPERATION).shouldBe(enabled).click();
        button("Отправить").shouldNotBe(visible, OPERATION);
    }

    private void assertOnlySelected(SelenideElement row) {
        row.$("input[type='checkbox']").shouldBe(checked);
        $$("tbody input[type='checkbox']:checked").shouldHave(size(1));
    }

    private void filterById(TestProduct product) {
        SelenideElement input = $$("input[aria-label='ID продуктов']").filter(visible).first();
        String id = Long.toString(product.id());
        if (!input.has(value(id))) {
            input.setValue(id).pressEnter();
        }
        // Новая карточка может быть видна ещё в прежней выдаче. Ждём обновления счётчика после фильтрации.
        $$(".total-section").filter(visible).findBy(exactText("1 — 1 из 1")).shouldBe(visible);
        row(product);
    }

    private SelenideElement row(TestProduct product) {
        SelenideElement row = $$("tbody tr.ant-table-row").findBy(text(product.name())).shouldBe(visible);
        row.$$("a.product-link").findBy(exactText(Long.toString(product.id()))).shouldBe(visible);
        return row;
    }

}
