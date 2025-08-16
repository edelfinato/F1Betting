package it.elia.f1betting.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "betting_session",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_session_external_session_key", columnNames = {"external_session_key", "provider"})
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_session_key")
    private Long externalSessionKey;

    @Column(name = "provider", length = 50)
    private String provider;

    @Column(name = "session_name", length = 200)
    private String sessionName;

    @Column(name = "session_type", length = 50)
    private String sessionType;

    @Column(name = "country", length = 50)
    private String country;
    
    @Column(name = "session_year")
    private Integer year;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private Status status;

    public enum Status {
        ACTIVE,
        TERMINATED
    }
}
