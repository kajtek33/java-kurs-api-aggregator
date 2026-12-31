package pl.kurs.aggregator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AddressDto(String city, GeoDto geo) {
}
