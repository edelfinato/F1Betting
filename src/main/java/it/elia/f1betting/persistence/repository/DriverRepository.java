package it.elia.f1betting.persistence.repository;

import it.elia.f1betting.persistence.entity.DriverEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<DriverEntity, Long> {
    boolean existsByExternalSessionKey(Long externalSessionKey);
}
