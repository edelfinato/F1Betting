package it.elia.f1betting.openf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class OpenF1SessionDto {
    @JsonProperty("session_key")
    private Long sessionKey;
    @JsonProperty("meeting_key")
    private Integer meetingKey;
    @JsonProperty("session_name")
    private String sessionName;
    @JsonProperty("session_type")
    private String sessionType;
    @JsonProperty("country_name")
    private String country;
    @JsonProperty("year")
    private Integer year;
}
