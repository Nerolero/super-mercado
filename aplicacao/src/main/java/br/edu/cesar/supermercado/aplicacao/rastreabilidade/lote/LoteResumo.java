package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

import java.time.LocalDate;

/** Projeção de leitura do lote (nomes = aliases do JPQL, tipos = campos de LoteJpa). */
public interface LoteResumo {
	String getId();

	String getNumero();

	String getSku();

	LocalDate getValidade();

	int getQuantidade();

	String getSituacao();
}
