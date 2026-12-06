package br.edu.cesar.lotetag.domain.estoque;

import java.util.List;
import java.util.Optional;

public interface TarefaRecorrenteRepository {
    TarefaRecorrente salvar(TarefaRecorrente tarefaRecorrente);
    Optional<TarefaRecorrente> buscarPorId(TarefaRecorrenteId id);
    List<TarefaRecorrente> buscarPorCategoria(CategoriaId categoriaId);
    List<TarefaRecorrente> buscarTodas();
}
