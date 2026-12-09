package br.edu.cesar.supermercado.dominio.comercial.preco;

import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;
import java.util.Comparator;

import br.edu.cesar.supermercado.dominio.comercial.promocao.AlvoPromocao;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * Monta o preço final do SKU vendido de um lote num dia: preço base, depois a promoção vigente do SKU, depois a do
 * lote (D91). É o que o PDV (Tomás) usa pela porta {@code ConsultaDePrecoFinal}.
 */
public class PrecoServico {
	private final PromocaoRepositorio promocoes;
	private final ConsultaDePrecoDeVenda precosDeVenda;

	public PrecoServico(PromocaoRepositorio promocoes, ConsultaDePrecoDeVenda precosDeVenda) {
		notNull(promocoes, "O repositório de promoções não pode ser nulo");
		notNull(precosDeVenda, "A consulta de preço de venda não pode ser nula");
		this.promocoes = promocoes;
		this.precosDeVenda = precosDeVenda;
	}

	public Preco precoFinal(SkuId sku, LoteId lote, LocalDate dia) {
		notNull(sku, "O SKU não pode ser nulo");
		notNull(dia, "O dia não pode ser nulo");
		var precoDeVenda = precosDeVenda.obter(sku)
				.orElseThrow(() -> new IllegalStateException("SKU sem preço de venda: " + sku.getValor()));
		Preco preco = new PrecoBase(precoDeVenda);
		var vigentes = promocoes.pesquisarAtivas(sku).stream()
				.filter(promocao -> promocao.vigenteEm(dia))
				.filter(promocao -> promocao.getAlvo() == AlvoPromocao.SKU || promocao.getLote().equals(lote))
				.sorted(Comparator.comparing(promocao -> promocao.getAlvo().ordinal())) // SKU antes de LOTE
				.toList();
		for (var promocao : vigentes) {
			preco = new PrecoComPromocao(preco, promocao);
		}
		return preco;
	}
}
