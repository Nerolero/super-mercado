package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;

/**
 * Publicado por Devoluções (Tomás) quando o gerente define a destinação de uma Devolução de Cliente (B2C).
 * Observado por Rastreabilidade: com {@link DestinacaoDevolucao#RETORNAR_AO_ESTOQUE} as unidades voltam ao
 * lote; com {@link DestinacaoDevolucao#AVARIA} o lote não muda.
 */
public class DevolucaoDeClienteDestinada {
	private final VendaId venda;
	private final SkuId sku;
	private final LoteId lote;
	private final int quantidade;
	private final DestinacaoDevolucao destinacao;
	private final LocalDateTime ocorreuEm;

	public DevolucaoDeClienteDestinada(VendaId venda, SkuId sku, LoteId lote, int quantidade,
			DestinacaoDevolucao destinacao, LocalDateTime ocorreuEm) {
		notNull(venda, "A venda não pode ser nula");
		notNull(sku, "O SKU não pode ser nulo");
		notNull(lote, "O lote não pode ser nulo");
		isTrue(quantidade > 0, "A quantidade deve ser maior que zero");
		notNull(destinacao, "A destinação não pode ser nula");
		notNull(ocorreuEm, "A data não pode ser nula");
		this.venda = venda;
		this.sku = sku;
		this.lote = lote;
		this.quantidade = quantidade;
		this.destinacao = destinacao;
		this.ocorreuEm = ocorreuEm;
	}

	public VendaId getVenda() {
		return venda;
	}

	public SkuId getSku() {
		return sku;
	}

	public LoteId getLote() {
		return lote;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public DestinacaoDevolucao getDestinacao() {
		return destinacao;
	}

	public LocalDateTime getOcorreuEm() {
		return ocorreuEm;
	}

	@Override
	public String toString() {
		return "DevolucaoDeClienteDestinada[" + venda + ", " + lote + " x" + quantidade + ", " + destinacao + "]";
	}
}
