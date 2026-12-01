package org.example;

import java.net.URI;
import java.util.Set;

public final class Stand {
    private Stand() { }

    public static String origin() {
        String value = System.getProperty("gisp.baseUrl", System.getenv("GISP_BASE_URL"));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Укажите адрес тестового стенда в GISP_BASE_URL или -Dgisp.baseUrl");
        }
        URI uri = URI.create(value.strip());
        if (uri.getHost() == null || !Set.of("http", "https").contains(uri.getScheme())
                || uri.getRawUserInfo() != null || uri.getRawQuery() != null || uri.getRawFragment() != null
                || !(uri.getPath().isEmpty() || uri.getPath().equals("/"))) {
            throw new IllegalArgumentException("Адрес стенда должен содержать схему, хост и при необходимости порт");
        }
        if (uri.getHost().equalsIgnoreCase("gisp.gov.ru") || uri.getHost().equalsIgnoreCase("www.gisp.gov.ru")) {
            throw new IllegalArgumentException("Для smoke-набора требуется тестовый стенд с демо-ролями");
        }
        return uri.getScheme() + "://" + uri.getRawAuthority();
    }
}
