package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

/** Projeção de leitura de uma movimentação do lote (nomes = aliases do JPQL, tipos = campos de MovimentacaoDeLoteJpa). */
public interface MovimentacaoDeLoteResumo {
	String getTipo();

	int getQuantidade();

	String getMotivo();
}
