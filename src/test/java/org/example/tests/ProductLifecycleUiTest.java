package org.example.tests;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.qameta.allure.Allure;
import org.example.api.BrowserRequest;
import org.example.api.CatalogApi;
import org.example.auth.DemoRole;
import org.example.pages.product.CompanyProducts;
import org.example.pages.product.ModerationProducts;
import org.example.pages.product.TestProduct;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static org.junit.jupiter.api.Assertions.*;

class ProductLifecycleUiTest extends StandUiTest {
    private static final Duration CATALOG_TIMEOUT = Duration.ofSeconds(75);
    private final CompanyProducts company = new CompanyProducts();
    private final ModerationProducts moderation = new ModerationProducts();
    private final CatalogApi catalog = new CatalogApi();

    @Test
    @Tag("lifecycle")
    @DisplayName("Полный цикл — создание, проверка, подписание, публикация и снятие по подписанному запросу")
    void submitPublishAndWithdraw() {
        enter(DemoRole.REPRESENTATIVE);
        TestProduct product = Allure.step("Создать карточку и проверить сохранённые данные", company::create);
        Allure.parameter("ID тестовой продукции", product.id());
        Allure.parameter("Наименование", product.name());
        assertFalse(isPublic(product), "Новая карточка уже появилась в публичном каталоге");
        Allure.step("Проверить запрет подписи без проверки, проверить карточку и отправить реестр",
                () -> company.verifyAndSubmit(product));

        enter(DemoRole.MODERATOR);
        Allure.step("Взять заявку на модерацию", () -> moderation.takeApplication(product, false));
        String approved = "Описание подтверждено модератором для карточки QA " + product.id();
        int publicationStatus = Allure.step("Сохранить правку в черновике, повторно открыть его и опубликовать",
                () -> moderation.reviewAndPublish(product, approved));

        // Сервер может изменить статус карточки даже при ошибке в ответе на публикацию.
        assertAll("Опубликованная карточка " + product.id(),
                () -> Allure.step("Проверить ответ сервера на публикацию",
                        () -> BrowserRequest.assertSuccess(ModerationProducts.PUBLISH, publicationStatus)),
                () -> Allure.step("Проверить видимость и утверждённое описание через публичный API",
                        () -> assertPublishedData(product, approved)),
                () -> withdraw(product));
    }

    private void assertPublishedData(TestProduct product, String approved) {
        awaitVisibility(product, true);
        AtomicReference<String> lastDescription = new AtomicReference<>();
        new FluentWait<>(product).withTimeout(CATALOG_TIMEOUT).pollingEvery(Duration.ofSeconds(5))
                .withMessage(() -> "В публичной карточке " + product.id() + " ожидалось описание «"
                        + approved + "», получено «" + lastDescription.get() + "»")
                .until(p -> {
                    JsonObject detail = catalog.detail(p.id());
                    assertEquals(p.id(), detail.get("id").getAsLong());
                    assertEquals(p.name(), detail.get("name").getAsString());
                    JsonElement value = detail.get("description");
                    String actual = value == null || value.isJsonNull() ? null : value.getAsString();
                    lastDescription.set(actual);
                    return approved.equals(actual);
                });
    }

    private void withdraw(TestProduct product) {
        enter(DemoRole.REPRESENTATIVE);
        Allure.step("Проверить статус «В каталоге», запросить снятие и отправить подписанный запрос",
                () -> company.requestWithdrawal(product));
        enter(DemoRole.SUPER_MODERATOR);
        Allure.step("Взять в работу заявку с отметкой «Запрос снятия с публикации»",
                () -> moderation.takeApplication(product, true));
        int status = Allure.step("Указать причину и снять свою тестовую карточку с публикации",
                () -> moderation.withdraw(product));
        assertAll("Результат снятия карточки " + product.id(),
                () -> Allure.step("Проверить ответ сервера на снятие с публикации",
                        () -> BrowserRequest.assertSuccess(ModerationProducts.WITHDRAW, status)),
                () -> Allure.step("Найти ту же карточку во вкладке «Снято с публикации»",
                        () -> moderation.assertArchived(product)),
                () -> Allure.step("Проверить исчезновение продукции из публичного поиска",
                        () -> awaitVisibility(product, false)));
    }

    private void enter(DemoRole role) {
        Allure.step("Войти в отдельной сессии и открыть рабочий раздел — " + role.title, () -> {
            closeWebDriver();
            login(role);
            openManagement();
        });
    }

    private void awaitVisibility(TestProduct product, boolean expected) {
        new FluentWait<>(product).withTimeout(CATALOG_TIMEOUT).pollingEvery(Duration.ofSeconds(2))
                .withMessage("Ожидаемая видимость карточки " + product.id() + " в публичном поиске: " + expected)
                .until(p -> isPublic(p) == expected);
    }

    private boolean isPublic(TestProduct product) {
        return catalog.search(product.name(), 1, 12).getAsJsonArray("data").asList().stream()
                .map(item -> item.getAsJsonObject())
                .anyMatch(item -> item.get("id").getAsLong() == product.id());
    }
}
