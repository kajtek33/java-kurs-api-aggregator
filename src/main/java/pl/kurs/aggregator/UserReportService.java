package pl.kurs.aggregator;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class UserReportService {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    public static UserReport getUserReport(Long userId) {
        UserDto user = ApiClient.get("https://jsonplaceholder.typicode.com/users/" + userId, UserDto.class);
        TodoDto[] todos = ApiClient.get("https://jsonplaceholder.typicode.com/users/" + userId + "/todos", TodoDto[].class);

        List<TodoDto> pendingTodos = Arrays.stream(todos)
                .filter(todo -> !todo.completed())
                .toList();

        PostDto[] posts = ApiClient.get("https://jsonplaceholder.typicode.com/users/" + userId + "/posts", PostDto[].class);

        List<PostDto> latestPosts = Arrays.stream(posts)
                .sorted(Comparator.comparing(PostDto::id).reversed())
                .limit(3)
                .toList();

        Double lat = user.address().geo().lat();
        Double lng = user.address().geo().lng();

        WeatherDto weather = ApiClient.get("https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lng + "&current=temperature_2m,wind_speed_10m", WeatherDto.class);

        return new UserReport(user, pendingTodos, latestPosts, weather);
    }

    public static UserReport getUserReportAsync(Long userId) {
        UserDto user = ApiClient.get("https://jsonplaceholder.typicode.com/users/" + userId, UserDto.class);

        CompletableFuture<TodoDto[]> todosFuture = ApiClient.getAsync("https://jsonplaceholder.typicode.com/users/" + userId + "/todos", TodoDto[].class).exceptionally(e -> {
            System.out.println("BRAK ODPOWIEDZI ZE STRONY ZADAŃ: " + e.getMessage());
            return new TodoDto[0];
        });

        CompletableFuture<PostDto[]> postsFuture = ApiClient.getAsync("https://jsonplaceholder.typicode.com/users/" + userId + "/posts", PostDto[].class).exceptionally(e -> {
            System.out.println("BRAK ODPOWIEDZI ZE STRONY POSTÓW: " + e.getMessage());
            return new PostDto[0];
        });

        Double lat = user.address().geo().lat();
        Double lng = user.address().geo().lng();

        CompletableFuture<WeatherDto> weatherFuture = ApiClient.getAsync("https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lng + "&current=temperature_2m,wind_speed_10m", WeatherDto.class).exceptionally(e -> {
                    System.out.println("BRAK ODPOWIEDZI ZE STRONY POGODY: " + e.getMessage());
                    return null;
                });

        CompletableFuture.allOf(todosFuture, postsFuture, weatherFuture).join();
        TodoDto[] todos = todosFuture.join();
        PostDto[] posts = postsFuture.join();
        WeatherDto weather = weatherFuture.join();

        List<TodoDto> pendingTodos = Arrays.stream(todos)
                .filter(todo -> !todo.completed())
                .toList();

        List<PostDto> latestPosts = Arrays.stream(posts)
                .sorted(Comparator.comparing(PostDto::id).reversed())
                .limit(3)
                .toList();

        return new UserReport(user, pendingTodos, latestPosts, weather);
    }

    public static void saveReport(UserReport report) {
        String fileName = "report-" + report.user().id() + ".json";

        try {
            OBJECT_MAPPER.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(fileName), report);
        } catch (IOException e) {
            throw new RuntimeException("BŁĄD ZAPISU PLIKU: " + fileName, e);
        }
    }
}
