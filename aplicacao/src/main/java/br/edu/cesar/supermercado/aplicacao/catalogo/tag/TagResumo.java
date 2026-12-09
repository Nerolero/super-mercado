package br.edu.cesar.supermercado.aplicacao.catalogo.tag;

/** Projeção de leitura da Tag (nomes = aliases do JPQL). {@code produtos} = quantos SKUs usam a tag. */
public interface TagResumo {
	String getId();

	String getDescricao();

	boolean isBase();

	long getProdutos();
}
