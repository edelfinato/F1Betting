package it.elia.f1betting.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@AllArgsConstructor(staticName = "of")
@EqualsAndHashCode
@NoArgsConstructor
public class SessionDriverId implements Serializable {

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "driver_id")
    private Long driverId;
}
