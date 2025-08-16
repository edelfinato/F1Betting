package it.elia.f1betting.persistence.repository;

import it.elia.f1betting.persistence.entity.SessionDriverEntity;
import it.elia.f1betting.persistence.entity.SessionDriverId;
import it.elia.f1betting.persistence.entity.SessionEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionDriverRepository extends JpaRepository<SessionDriverEntity, SessionDriverId> {

    /**
     * Find all drivers for a session with eager loading of driver data
     * 
     * @param session the session entity
     * @return list of session-driver relationships
     */
    @EntityGraph(attributePaths = {"driver"})
    List<SessionDriverEntity> findBySession(SessionEntity session);

}
