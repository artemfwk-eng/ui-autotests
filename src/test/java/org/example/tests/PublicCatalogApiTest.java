package org.example.tests;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.example.api.CatalogApi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("api")
class PublicCatalogApiTest {
    private final CatalogApi catalog = new CatalogApi();

    @Test
    @DisplayName("API — опубликованная продукция находится по названию и открывается по тому же ID")
    void publishedProductCanBeFoundAndOpened() {
        JsonObject page = catalog.search("", 1, 3);
        JsonArray rows = page.getAsJsonArray("data");
        assertFalse(rows.isEmpty(), "Для smoke нужна хотя бы одна опубликованная позиция");
        assertTrue(rows.size() <= 3, "API превысил запрошенный размер страницы");
        assertEquals(1, page.getAsJsonObject("meta").get("current_page").getAsInt());
        JsonObject sample = rows.get(0).getAsJsonObject();
        long id = sample.get("id").getAsLong();
        String name = sample.get("name").getAsString();
        assertTrue(id > 0 && !name.isBlank(), "У позиции должны быть ID и наименование");

        JsonArray matches = catalog.search(name, 1, 12).getAsJsonArray("data");
        assertTrue(matches.asList().stream().map(JsonElement::getAsJsonObject)
                .anyMatch(p -> p.get("id").getAsLong() == id && name.equals(p.get("name").getAsString())),
                () -> "Позиция " + id + " отсутствует в результатах поиска по полному наименованию");

        JsonObject detail = catalog.detail(id);
        assertEquals(id, detail.get("id").getAsLong());
        assertEquals(name, detail.get("name").getAsString());
        assertEquals(sample.getAsJsonObject("company").get("id"), detail.getAsJsonObject("company").get("id"),
                "В списке и карточке должны совпадать производители");
    }

    @Test
    @DisplayName("API — запрос с отсутствующим наименованием возвращает пустую выдачу")
    void unknownNameReturnsNoProducts() {
        JsonObject result = catalog.search("QA" + UUID.randomUUID().toString().replace("-", ""), 1, 12);
        assertTrue(result.getAsJsonArray("data").isEmpty(), "В результатах появились посторонние позиции");
        assertEquals(0, result.getAsJsonObject("meta").get("total").getAsInt());
    }

    @Test
    @DisplayName("API — справочник связывает этапы подачи, публикации и снятия с нужными статусами")
    void lifecycleStatusesAreAvailable() {
        Map<String, String> statuses = new HashMap<>();
        for (JsonElement element : catalog.references().getAsJsonArray("productStatuses")) {
            JsonObject status = element.getAsJsonObject();
            statuses.put(status.get("code").getAsString(), status.get("name").getAsString());
        }
        assertAll(
                () -> assertEquals("Новая", statuses.get("new")),
                () -> assertEquals("Заявка", statuses.get("proposal")),
                () -> assertEquals("В каталоге", statuses.get("product")),
                () -> assertEquals("Снята с публикации", statuses.get("outdated")));
    }
}
