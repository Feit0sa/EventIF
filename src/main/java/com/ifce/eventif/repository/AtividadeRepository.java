package com.ifce.eventif.repository;

import com.ifce.eventif.model.Atividade;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Atividade a WHERE a.id = :id
            """)
    Optional<Atividade> findByIdForUpdate(@Param("id") Long id);
}