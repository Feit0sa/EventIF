package com.ifce.eventif.repository;

import com.ifce.eventif.model.Evento;
import com.ifce.eventif.model.StatusEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    Page<Evento> findByStatus(StatusEvento status, Pageable pageable);

    Page<Evento> findByStatusAndCategoriaId(StatusEvento status, Long categoriaId, Pageable pageable);

    List<Evento> findByOrganizadorIdOrderByDataInicioDesc(Long organizadorId);

    boolean existsByCategoriaId(Long categoriaId);

    @Query("""
            SELECT DISTINCT e FROM Inscricao i JOIN i.atividade a JOIN a.evento e
            WHERE i.usuario.id = :uid ORDER BY e.dataInicio DESC
            """)
    List<Evento> findInscritosPor(@Param("uid") Long usuarioId);

    boolean existsByTituloIgnoreCase(String titulo);
}