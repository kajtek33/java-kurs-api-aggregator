package pl.kurs.aggregator;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class ApiClient {
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static <T> T get(String url, Class<T> type) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            return handleResponse(response, type);
        } catch (IOException e) {
            throw  new RuntimeException("BŁĘDNE POŁĄCZENIE: " + url, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("PRZERWANE ŻĄDANIE: " + url, e);
        }
    }

    private static <T> T handleResponse(HttpResponse<String> response, Class<T> type) {
        int code = response.statusCode();
        String body = response.body();

        if (code >= 400 && code <= 499) {
            throw new ApiClientException(code, body);
        }

        if (code >= 500) {
            throw new ApiServerException(code ,body);
        }

        try {
            return OBJECT_MAPPER.readValue(body, type);
        } catch (IOException e) {
            throw new RuntimeException("BŁĘDNY ODCZYT JSON: ", e);
        }
    }

    public static <T> CompletableFuture<T> getAsync(String url, Class<T> type) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();
        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> handleResponse(response, type));
    }

    public static <T> T getWithRetry(String url, Class<T> type, int maxAttempts) {
        long delay = 100;

        for (int i = 1; i <= maxAttempts ; i++) {
            try {
                return get(url, type);
            } catch (ApiServerException e) {
                System.out.println("PRÓBA: " + i + " NIEUDANA: " + e.getMessage());

                if (i == maxAttempts) {
                    throw e;
                }

                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("PRZERWANE ŻĄDANIE: " + url, ex);
                }
                delay = delay * 2;
            }
        }
        throw new IllegalArgumentException("LICZBA PRÓB MUSI BYĆ WIĘKSZA OD ZERA");
    }
}
