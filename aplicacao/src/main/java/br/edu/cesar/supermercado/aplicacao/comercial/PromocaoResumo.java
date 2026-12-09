package br.edu.cesar.supermercado.aplicacao.comercial;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Projeção de leitura da Promoção (nomes = aliases do JPQL), com a descrição do SKU e o número do lote. */
public interface PromocaoResumo {
	String getId();

	String getNome();

	String getAlvo();

	String getSku();

	String getSkuDescricao();

	String getLote();

	String getLoteNumero();

	BigDecimal getPercentual();

	LocalDate getInicio();

	LocalDate getFim();

	String getSituacao();
}
