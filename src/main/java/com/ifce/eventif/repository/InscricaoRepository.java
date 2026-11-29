package com.ifce.eventif.repository;

import com.ifce.eventif.model.Inscricao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {
    boolean existsByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);
    Optional<Inscricao> findByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);
    long countByAtividadeId(Long atividadeId);
    long countByUsuarioIdAndAtividadeEventoId(Long usuarioId, Long eventoId);
    List<Inscricao> findByUsuarioIdAndAtividadeEventoId(Long usuarioId, Long eventoId);
}