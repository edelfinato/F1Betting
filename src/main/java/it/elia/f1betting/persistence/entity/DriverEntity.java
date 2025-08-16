package it.elia.f1betting.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "driver")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;
    
    @Column(name = "external_session_key")
    private Long externalSessionKey;
    
    @Column(name = "provider", length = 50)
    private String provider;
}
