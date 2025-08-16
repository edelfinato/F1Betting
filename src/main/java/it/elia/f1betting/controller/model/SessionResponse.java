package it.elia.f1betting.controller.model;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionResponse {
    private Long id;
    private Long externalId;
    private String name;
    private String type;
    private String country;
    private Integer year;
    private List<SessionDriver> drivers;
}