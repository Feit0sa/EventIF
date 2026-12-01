package com.ifce.eventif.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lista_espera",
        uniqueConstraints = @UniqueConstraint(name = "uk_lista_espera_usuario_atividade",
                columnNames = {"usuario_id", "atividade_id"}))
public class ListaEspera {

    public ListaEspera() {
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario usuario;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Atividade atividade;

    public Long getId() {
        return id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Atividade getAtividade() {
        return atividade;
    }

    public void setAtividade(Atividade atividade) {
        this.atividade = atividade;
    }
}