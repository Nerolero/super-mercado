package br.edu.cesar.lotetag.application.estoque;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;
import br.edu.cesar.lotetag.domain.estoque.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/** Inativar, reativar, mudar de categoria e excluir (só sem lotes). */
public class AlterarProduto {
    private final ProdutoRepository produtos;
    private final CategoriaRepository categorias;
    private final LoteRepository lotes;

    public AlterarProduto(ProdutoRepository produtos, CategoriaRepository categorias, LoteRepository lotes) {
        this.produtos = produtos;
        this.categorias = categorias;
        this.lotes = lotes;
    }

    public void inativar(ProdutoId id) {
        Produto produto = buscar(id);
        produto.inativar();
        produtos.salvar(produto);
    }

    public void reativar(ProdutoId id) {
        Produto produto = buscar(id);
        produto.reativar();
        produtos.salvar(produto);
    }

    public void mudarCategoria(ProdutoId id, CategoriaId categoriaId) {
        exigir(categorias.buscarPorId(categoriaId).isPresent(), "Categoria não encontrada");
        Produto produto = buscar(id);
        produto.mudarCategoria(categoriaId);
        produtos.salvar(produto);
    }

    public void excluir(ProdutoId id) {
        buscar(id);
        exigir(lotes.buscarPorProduto(id).isEmpty(), "Produto com lotes não pode ser excluído, apenas inativado");
        produtos.excluir(id);
    }

    private Produto buscar(ProdutoId id) {
        return produtos.buscarPorId(id).orElseThrow(() -> new RegraDeNegocioException("Produto não encontrado"));
    }
}
