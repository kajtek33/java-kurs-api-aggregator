package pl.kurs.aggregator;

import java.util.List;

public record UserReport(UserDto user, List<TodoDto> pendingTodos, List<PostDto> latestPosts, WeatherDto weather) {
}
