package br.edu.cesar.lotetag.domain.estoque;

import java.util.List;
import java.util.Optional;

public interface LoteRepository {
    Lote salvar(Lote lote);
    Optional<Lote> buscarPorId(LoteId id);
    List<Lote> buscarPorProduto(ProdutoId produtoId);
    List<Lote> buscarTodos();
}
