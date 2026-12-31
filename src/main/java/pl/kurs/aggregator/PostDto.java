package pl.kurs.aggregator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PostDto(Long id, String title, String body) {
}
