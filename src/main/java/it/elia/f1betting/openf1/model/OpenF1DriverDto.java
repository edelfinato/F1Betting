package it.elia.f1betting.openf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class OpenF1DriverDto {
    @JsonProperty("driver_number")
    private Integer driverNumber;
    @JsonProperty("full_name")
    private String fullName;
}
