package br.edu.cesar.lotetag.application.estoque;

import br.edu.cesar.lotetag.domain.estoque.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

public class ExcluirCategoria {
    private final CategoriaRepository categorias;
    private final ProdutoRepository produtos;

    public ExcluirCategoria(CategoriaRepository categorias, ProdutoRepository produtos) {
        this.categorias = categorias;
        this.produtos = produtos;
    }

    public void executar(CategoriaId id) {
        exigir(categorias.buscarPorId(id).isPresent(), "Categoria não encontrada");
        exigir(produtos.buscarPorCategoria(id).isEmpty(), "Categoria com produtos não pode ser excluída");
        categorias.excluir(id);
    }
}
