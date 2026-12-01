package org.example.pages.product;

import com.codeborne.selenide.SelenideElement;

import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$$;
import static org.example.pages.product.ProductControls.choose;

final class ProductCharacteristics {
    private record Characteristic(String name, String value) { }
    private static final List<Characteristic> EXAMPLES = List.of(
            new Characteristic("Количество образцов в упаковке", "5"),
            new Characteristic("Количество упаковок в коробке", "2"),
            new Characteristic("Количество коробок в партии", "10"));

    void fill() {
        openAdditional();
        for (Characteristic item : EXAMPLES) {
            $$("a.ant-dropdown-trigger").filter(visible).findBy(exactText("Добавить характеристики")).click();
            $$(".ant-dropdown-menu-item").filter(visible).findBy(exactText("Добавить характеристику")).click();
            SelenideElement dialog = $$("nz-modal-container").filter(visible)
                    .findBy(text("Добавить дополнительную характеристику"));
            dialog.$("#name").setValue(item.name());
            choose(dialog.$("#measure"), "Штука");
            dialog.$("#type").click();
            $$("nz-option-item").filter(visible).findBy(exactText("Числовая характеристика")).click();
            dialog.$("#spec-numeric-value-0").setValue(item.value()).pressTab();
            // Проверка наименования завершается на сервере после ухода из поля.
            dialog.$("#name").shouldHave(cssClass("ng-valid"));
            dialog.$$("button").findBy(exactText("Сохранить")).shouldBe(enabled).click();
            dialog.shouldNotBe(visible);
            assertRow(item);
        }
    }

    void assertSaved() {
        openAdditional();
        EXAMPLES.forEach(this::assertRow);
    }

    private void openAdditional() {
        $$("[role='tab']").filter(visible).findBy(exactText("Технические характеристики")).click();
        $$("[role='tab']").filter(visible).findBy(exactText("Дополнительные")).click();
    }

    private void assertRow(Characteristic item) {
        SelenideElement row = $$("tbody tr").filter(visible).findBy(text(item.name()));
        row.shouldHave(text("Штука")).$$("td").findBy(exactText(item.value())).shouldBe(visible);
    }
}
