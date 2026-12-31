package pl.kurs.aggregator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CountryDto(String name, String capital, Long population) {
}
