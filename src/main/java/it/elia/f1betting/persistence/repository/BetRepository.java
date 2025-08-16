package it.elia.f1betting.persistence.repository;

import it.elia.f1betting.persistence.entity.BetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BetRepository extends JpaRepository<BetEntity, Long> {

    List<BetEntity> findBySessionIdAndStatus(Long sessionId, BetEntity.Status status);
}