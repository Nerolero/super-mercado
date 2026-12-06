package br.edu.cesar.lotetag.application.estoque;

import java.math.BigDecimal;
import java.util.UUID;

import br.edu.cesar.lotetag.domain.estoque.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

public class CadastrarProduto {
    private final ProdutoRepository produtos;
    private final CategoriaRepository categorias;

    public CadastrarProduto(ProdutoRepository produtos, CategoriaRepository categorias) {
        this.produtos = produtos;
        this.categorias = categorias;
    }

    public ProdutoId executar(NovoProduto novo) {
        CategoriaId categoriaId = new CategoriaId(novo.categoriaId());
        exigir(categorias.buscarPorId(categoriaId).isPresent(), "Categoria não encontrada");
        CodigoDeBarras codigo = new CodigoDeBarras(novo.codigoDeBarras());
        Produto produto = new Produto(new ProdutoId(UUID.randomUUID().toString()), novo.nome(), codigo, categoriaId,
                novo.preco(), novo.estoqueMinimo());
        exigir(!produtos.existePorCodigoDeBarras(codigo), "Código de barras já cadastrado");
        return produtos.salvar(produto).getId();
    }

    public record NovoProduto(String nome, String codigoDeBarras, String categoriaId, BigDecimal preco,
                              int estoqueMinimo) {
    }
}
