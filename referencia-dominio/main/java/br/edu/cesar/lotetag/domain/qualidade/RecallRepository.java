package br.edu.cesar.lotetag.domain.qualidade;

import java.util.List;
import java.util.Optional;

public interface RecallRepository {
    Recall salvar(Recall recall);
    Optional<Recall> buscarPorId(RecallId id);
    boolean existePorNumero(String numero);
    List<Recall> buscarTodos();
}
