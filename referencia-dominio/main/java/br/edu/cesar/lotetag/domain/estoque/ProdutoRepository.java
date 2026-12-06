package br.edu.cesar.lotetag.domain.estoque;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository {
    Produto salvar(Produto produto);
    Optional<Produto> buscarPorId(ProdutoId id);
    boolean existePorCodigoDeBarras(CodigoDeBarras codigo);
    List<Produto> buscarPorCategoria(CategoriaId categoriaId);
    List<Produto> buscarTodos();
    void excluir(ProdutoId id);
}
