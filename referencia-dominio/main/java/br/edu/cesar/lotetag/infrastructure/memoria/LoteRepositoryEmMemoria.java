package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.estoque.*;

public class LoteRepositoryEmMemoria extends RepositorioEmMemoria<LoteId, Lote> implements LoteRepository {
    public LoteRepositoryEmMemoria() { super(Lote::getId); }

    @Override public Optional<Lote> buscarPorId(LoteId id) { return porId(id); }
    @Override public List<Lote> buscarPorProduto(ProdutoId produtoId) { return onde(l -> l.getProdutoId().equals(produtoId)); }
    @Override public List<Lote> buscarTodos() { return todos(); }
}
