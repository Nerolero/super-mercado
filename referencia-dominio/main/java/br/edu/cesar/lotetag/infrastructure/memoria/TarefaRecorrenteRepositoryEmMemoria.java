package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.estoque.*;

public class TarefaRecorrenteRepositoryEmMemoria extends RepositorioEmMemoria<TarefaRecorrenteId, TarefaRecorrente>
        implements TarefaRecorrenteRepository {
    public TarefaRecorrenteRepositoryEmMemoria() { super(TarefaRecorrente::getId); }

    @Override public Optional<TarefaRecorrente> buscarPorId(TarefaRecorrenteId id) { return porId(id); }
    @Override public List<TarefaRecorrente> buscarPorCategoria(CategoriaId categoriaId) { return onde(t -> t.getCategoriaId().equals(categoriaId)); }
    @Override public List<TarefaRecorrente> buscarTodas() { return todos(); }
}
