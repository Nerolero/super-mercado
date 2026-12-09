package br.edu.cesar.supermercado.dominio.motoredr.regra;

import static org.apache.commons.lang3.Validate.notNull;

import java.util.ArrayList;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * O que o Motor sabe sobre o evento na hora de avaliar: o gatilho, o SKU (com as tags) e, quando houver, o lote, o
 * estoque disponível e os dias para vencer. Montado pela aplicação a partir do evento (ex.: SellOutRegistrado).
 */
public class Fato {
	private final Gatilho gatilho;
	private final SkuId sku;
	private final LoteId lote;
	private final List<String> tags;
	private final Integer estoqueDisponivel;
	private final Integer diasParaVencer;

	public Fato(Gatilho gatilho, SkuId sku, LoteId lote, List<String> tags, Integer estoqueDisponivel,
			Integer diasParaVencer) {
		notNull(gatilho, "Informe o gatilho do evento");
		notNull(sku, "Informe o SKU do evento");
		this.gatilho = gatilho;
		this.sku = sku;
		this.lote = lote;
		this.tags = tags == null ? List.of() : List.copyOf(new ArrayList<>(tags));
		this.estoqueDisponivel = estoqueDisponivel;
		this.diasParaVencer = diasParaVencer;
	}

	/** Texto do evento para o histórico de execuções (Auditoria do EDR). */
	public String descrever() {
		var texto = new StringBuilder(gatilho.getNome()).append(": SKU ").append(sku.getValor());
		if (lote != null) {
			texto.append(", lote ").append(lote.getValor());
		}
		if (estoqueDisponivel != null) {
			texto.append(", estoque ").append(estoqueDisponivel);
		}
		if (diasParaVencer != null) {
			texto.append(", vence em ").append(diasParaVencer).append(diasParaVencer == 1 ? " dia" : " dias");
		}
		return texto.toString();
	}

	public Gatilho getGatilho() {
		return gatilho;
	}

	public SkuId getSku() {
		return sku;
	}

	/** null quando o evento não é de um lote. */
	public LoteId getLote() {
		return lote;
	}

	public List<String> getTags() {
		return tags;
	}

	public Integer getEstoqueDisponivel() {
		return estoqueDisponivel;
	}

	public Integer getDiasParaVencer() {
		return diasParaVencer;
	}
}
