package pl.kurs.aggregator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoDto(Double lat, Double lng) {
}
