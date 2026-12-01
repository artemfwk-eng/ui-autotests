package org.example.tests;

import org.example.auth.DemoRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

class RoleWorkspaceUiTest extends StandUiTest {
    @DisplayName("Доступ к рабочим разделам по ролям")
    @ParameterizedTest(name = "Вход, повторная загрузка и рабочий раздел — {0}")
    @EnumSource(DemoRole.class)
    void roleOpensItsWorkspace(DemoRole role) {
        login(role);
        refresh();
        assertRole(role);
        openManagement();
        if (role == DemoRole.REPRESENTATIVE) {
            $("h2.company").shouldHave(text("Производимая продукция"));
            tab("Управление продукцией").shouldHave(attribute("aria-selected", "true"));
            tab("История подачи").click();
            tab("История подачи").shouldHave(attribute("aria-selected", "true"));
            tab("Заявки").shouldNot(exist);
            return;
        }
        tab("Заявки").shouldHave(attribute("aria-selected", "true"));
        for (String section : List.of("Черновики", "Каталог", "Снято с публикации", "Заявки")) {
            tab(section).click();
            tab(section).shouldHave(attribute("aria-selected", "true"));
            $(".ant-table").shouldBe(visible);
        }
        var migration = $$("span").filter(visible).findBy(exactText("Миграция предприятия"));
        if (role == DemoRole.SUPER_MODERATOR) {
            migration.shouldBe(visible);
        } else {
            migration.shouldNot(exist);
        }
    }
}
