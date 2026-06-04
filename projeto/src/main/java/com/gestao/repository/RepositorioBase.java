package com.gestao.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public abstract class RepositorioBase<T> {
    protected final Map<Long, T> dados = new HashMap<>();
    protected final AtomicLong sequencia = new AtomicLong(1);

    public T salvar(T entidade, Long id) {
        dados.put(id, entidade);
        return entidade;
    }

    public Optional<T> buscarPorId(Long id) {
        return Optional.ofNullable(dados.get(id));
    }

    public List<T> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    public boolean existe(Long id) {
        return dados.containsKey(id);
    }

    public void remover(Long id) {
        dados.remove(id);
    }

    public long proximoId() {
        return sequencia.getAndIncrement();
    }
}
