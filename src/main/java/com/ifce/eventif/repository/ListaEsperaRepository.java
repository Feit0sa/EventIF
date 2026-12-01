package com.ifce.eventif.repository;

import com.ifce.eventif.model.ListaEspera;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ListaEsperaRepository extends JpaRepository<ListaEspera, Long> {
    boolean existsByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);
    Optional<ListaEspera> findFirstByAtividadeIdOrderByDataHoraAscIdAsc(Long atividadeId);
    List<ListaEspera> findByUsuarioIdAndAtividadeEventoId(Long usuarioId, Long eventoId);
    List<ListaEspera> findByUsuarioId(Long usuarioId);
    void deleteByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);
    void deleteByUsuarioIdAndAtividadeEventoId(Long usuarioId, Long eventoId);
}