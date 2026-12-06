package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.qualidade.*;

public class RecallRepositoryEmMemoria extends RepositorioEmMemoria<RecallId, Recall> implements RecallRepository {
    public RecallRepositoryEmMemoria() { super(Recall::getId); }

    @Override public Optional<Recall> buscarPorId(RecallId id) { return porId(id); }
    @Override public boolean existePorNumero(String numero) { return !onde(r -> r.getNumero().equalsIgnoreCase(numero)).isEmpty(); }
    @Override public List<Recall> buscarTodos() { return todos(); }
}
