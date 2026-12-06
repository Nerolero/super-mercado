package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.estoque.*;

public class CategoriaRepositoryEmMemoria extends RepositorioEmMemoria<CategoriaId, Categoria> implements CategoriaRepository {
    public CategoriaRepositoryEmMemoria() { super(Categoria::getId); }

    @Override public Optional<Categoria> buscarPorId(CategoriaId id) { return porId(id); }
    @Override public boolean existePorNome(String nome) { return !onde(c -> c.getNome().equalsIgnoreCase(nome)).isEmpty(); }
    @Override public List<Categoria> buscarTodas() { return todos(); }
    @Override public void excluir(CategoriaId id) { remover(id); }
}
