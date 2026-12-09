package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

import java.time.LocalDate;
import java.util.List;

public interface LoteRepositorioAplicacao {
	/** Todos os lotes do SKU, do que vence primeiro ao último, com a situação calculada para {@code hoje}. */
	List<LoteResumo> pesquisarResumos(String sku, LocalDate hoje);

	/** Movimentações de inventário do lote, na ordem em que foram aplicadas. */
	List<MovimentacaoDeLoteResumo> pesquisarMovimentacoes(String lote);
}
