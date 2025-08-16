package it.elia.f1betting.controller.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionDriver {
    private Integer driverId; // OpenF1 driver_number
    private String fullName;
    private Integer odds;
}
