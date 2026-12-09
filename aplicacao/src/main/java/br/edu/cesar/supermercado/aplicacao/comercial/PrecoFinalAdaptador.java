package br.edu.cesar.supermercado.aplicacao.comercial;

import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.cesar.supermercado.dominio.comercial.preco.PrecoServico;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDePrecoFinal;

/** Porta do PDV (Tomás) implementada pelo Comercial: o valor do {@code Preco} (Decorator). Substitui o PrecoFinalProvisorio. */
public class PrecoFinalAdaptador implements ConsultaDePrecoFinal {
	private final PrecoServico precoServico;

	public PrecoFinalAdaptador(PrecoServico precoServico) {
		notNull(precoServico, "O serviço de preços não pode ser nulo");
		this.precoServico = precoServico;
	}

	@Override
	public BigDecimal obter(SkuId sku, LoteId lote, LocalDate dia) {
		return precoServico.precoFinal(sku, lote, dia).getValor();
	}
}
