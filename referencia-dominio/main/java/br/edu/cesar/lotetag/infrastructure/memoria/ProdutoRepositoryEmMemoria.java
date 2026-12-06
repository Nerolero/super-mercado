package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.estoque.*;

public class ProdutoRepositoryEmMemoria extends RepositorioEmMemoria<ProdutoId, Produto> implements ProdutoRepository {
    public ProdutoRepositoryEmMemoria() { super(Produto::getId); }

    @Override public Optional<Produto> buscarPorId(ProdutoId id) { return porId(id); }
    @Override public boolean existePorCodigoDeBarras(CodigoDeBarras codigo) { return !onde(p -> p.getCodigoDeBarras().equals(codigo)).isEmpty(); }
    @Override public List<Produto> buscarPorCategoria(CategoriaId categoriaId) { return onde(p -> p.getCategoriaId().equals(categoriaId)); }
    @Override public List<Produto> buscarTodos() { return todos(); }
    @Override public void excluir(ProdutoId id) { remover(id); }
}
