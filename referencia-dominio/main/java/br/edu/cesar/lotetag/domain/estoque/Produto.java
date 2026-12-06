package br.edu.cesar.lotetag.domain.estoque;

import java.math.BigDecimal;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/** Raiz do agregado Produto. Pertence a uma só categoria, referenciada pelo identificador. */
public class Produto {
    private final ProdutoId id;
    private String nome;
    private final CodigoDeBarras codigoDeBarras;
    private CategoriaId categoriaId;
    private BigDecimal preco;
    private int estoqueMinimo;
    private boolean ativo;

    public Produto(ProdutoId id, String nome, CodigoDeBarras codigoDeBarras, CategoriaId categoriaId,
                   BigDecimal preco, int estoqueMinimo) {
        this(id, nome, codigoDeBarras, categoriaId, preco, estoqueMinimo, true);
    }

    public Produto(ProdutoId id, String nome, CodigoDeBarras codigoDeBarras, CategoriaId categoriaId,
                   BigDecimal preco, int estoqueMinimo, boolean ativo) {
        exigir(id != null, "Identificador do produto obrigatório");
        exigir(preenchido(nome), "Informe o nome do produto");
        exigir(codigoDeBarras != null, "Informe o código de barras");
        this.id = id;
        this.nome = nome.trim();
        this.codigoDeBarras = codigoDeBarras;
        mudarCategoria(categoriaId);
        alterarPreco(preco);
        alterarEstoqueMinimo(estoqueMinimo);
        this.ativo = ativo;
    }

    public void alterarPreco(BigDecimal preco) {
        exigir(preco != null && preco.signum() > 0, "O preço deve ser maior que zero");
        this.preco = preco;
    }

    public void alterarEstoqueMinimo(int estoqueMinimo) {
        exigir(estoqueMinimo >= 0, "O estoque mínimo não pode ser negativo");
        this.estoqueMinimo = estoqueMinimo;
    }

    /** Cada produto pertence a uma só categoria: mudar substitui a anterior. */
    public void mudarCategoria(CategoriaId categoriaId) {
        exigir(categoriaId != null, "Informe a categoria");
        this.categoriaId = categoriaId;
    }

    public void renomear(String nome) {
        exigir(preenchido(nome), "Informe o nome do produto");
        this.nome = nome.trim();
    }

    public void inativar() { ativo = false; }

    public void reativar() { ativo = true; }

    /** Item em falta: produto ativo com estoque disponível abaixo do mínimo. */
    public boolean emFalta(int estoqueDisponivel) {
        return ativo && estoqueDisponivel < estoqueMinimo;
    }

    public ProdutoId getId() { return id; }
    public String getNome() { return nome; }
    public CodigoDeBarras getCodigoDeBarras() { return codigoDeBarras; }
    public CategoriaId getCategoriaId() { return categoriaId; }
    public BigDecimal getPreco() { return preco; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public boolean isAtivo() { return ativo; }
}
