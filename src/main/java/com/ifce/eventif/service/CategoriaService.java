package com.ifce.eventif.service;

import com.ifce.eventif.exception.RegraNegocioException;
import com.ifce.eventif.model.Categoria;
import com.ifce.eventif.repository.CategoriaRepository;
import com.ifce.eventif.repository.EventoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            EventoRepository eventoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepository.findAll(Sort.by("nome"));
    }

    @Transactional(readOnly = true)
    public Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Categoria não encontrada."));
    }

    @Transactional
    public void criar(String nome) {
        String n = nome.trim();
        if (categoriaRepository.existsByNomeIgnoreCase(n)) {
            throw new RegraNegocioException("Já existe uma categoria com este nome.");
        }
        categoriaRepository.save(new Categoria(n));
    }

    @Transactional
    public boolean atualizar(Long id, String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Informe o nome da categoria.");
        }
        Categoria c = buscar(id);
        String n = nome.trim();
        if (c.getNome().equalsIgnoreCase(n)) {
            return false;
        }
        if (categoriaRepository.existsByNomeIgnoreCase(n)) {
            throw new RegraNegocioException("Já existe uma categoria com este nome.");
        }
        c.setNome(n);
        return true;
    }

    @Transactional
    public void excluir(Long id) {
        Categoria c = buscar(id);
        if (eventoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException(
                    "Não é possível excluir a categoria \"" + c.getNome() + "\": existem eventos vinculados a ela.");
        }
        categoriaRepository.delete(c);
    }
}