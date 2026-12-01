package org.example.tests;

import org.example.api.CatalogApi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("api")
class ModerationAccessApiTest {
    @Test
    @DisplayName("API — список продукции для модерации требует авторизации")
    void guestCannotReadModerationQueue() {
        int status = new CatalogApi().moderationQueueStatusAsGuest();
        assertEquals(401, status, "Гостевой запрос к очереди модерации должен получить HTTP 401");
    }
}
