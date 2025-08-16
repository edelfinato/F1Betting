package it.elia.f1betting.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "session_driver")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionDriverEntity {

    @EmbeddedId
    private SessionDriverId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("sessionId")
    @JoinColumn(name = "session_id", foreignKey = @ForeignKey(name = "fk_sd_session"))
    private SessionEntity session;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("driverId")
    @JoinColumn(name = "driver_id", foreignKey = @ForeignKey(name = "fk_sd_driver"))
    private DriverEntity driver;

    @Column(name = "odds", nullable = false)
    private Integer odds;
}
