package org.example.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.example.Stand;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class CatalogApi {
    private static final Gson JSON = new Gson();

    private RequestSpecification request() {
        return given().baseUri(Stand.origin()).basePath("/mapm/api")
                .accept(ContentType.JSON).redirects().follow(false)
                .config(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .connectTimeout(Duration.ofSeconds(10))
                        .readTimeout(Duration.ofSeconds(30))));
    }

    public int moderationQueueStatusAsGuest() {
        return request().get("/product-form/products").statusCode();
    }

    public JsonObject search(String name, int page, int pageSize) {
        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("status_code", "product");
        if (!name.isEmpty()) {
            filters.put("name", name);
        }
        String body = JSON.toJson(Map.of("page", page, "per_page", pageSize, "filters", filters,
                "use_ai_search", false, "is_relevant_search", false,
                "order", List.of(Map.of("field", "updated_at", "direction", "desc"))));
        return json(request().contentType("application/json; charset=UTF-8").body(body).post("/product-list"),
                "POST /product-list");
    }

    public JsonObject detail(long id) {
        return json(request().get("/product-detail/{id}", id), "GET /product-detail/" + id);
    }

    public JsonObject references() {
        return json(request().get("/product-references"), "GET /product-references");
    }

    private JsonObject json(Response response, String operation) {
        assertEquals(200, response.statusCode(), operation);
        response.then().contentType(ContentType.JSON);
        return JsonParser.parseString(response.asString()).getAsJsonObject();
    }
}
