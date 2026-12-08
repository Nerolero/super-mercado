package br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

import java.time.LocalDateTime;

import br.edu.cesar.supermercado.dominio.compartilhado.DestinacaoDevolucao;
import br.edu.cesar.supermercado.dominio.compartilhado.DevolucaoDeClienteDestinada;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

/**
 * Devolução de Cliente (raiz do agregado, B2C): retorno ao caixa de item vendido, por defeito ou
 * arrependimento; referencia a venda e o lote. A destinação é decidida depois pelo gerente.
 * INV-DEVCLI-1 A devolução é feita em até {@value #PRAZO_EM_DIAS} dias depois da venda (decisoes D57).
 * INV-DEVCLI-2 A destinação é definida uma única vez.
 */
public class DevolucaoDeCliente {
	/** Prazo para devolver, em dias corridos contados da data da venda. */
	public static final int PRAZO_EM_DIAS = 7;

	private final DevolucaoDeClienteId id;
	private final VendaId venda;
	private final SkuId sku;
	private final LoteId lote;
	private final int quantidade;
	private final MotivoDevolucao motivo;
	private final LocalDateTime registradaEm;
	private DestinacaoDevolucao destinacao;
	private LocalDateTime destinadaEm;

	/** Registra uma devolução nova, ainda sem destinação. */
	public DevolucaoDeCliente(DevolucaoDeClienteId id, VendaId venda, SkuId sku, LoteId lote, int quantidade,
			MotivoDevolucao motivo, LocalDateTime registradaEm) {
		this(id, venda, sku, lote, quantidade, motivo, registradaEm, null, null);
	}

	/** Reconstrói uma devolução já existente (repositório). */
	public DevolucaoDeCliente(DevolucaoDeClienteId id, VendaId venda, SkuId sku, LoteId lote, int quantidade,
			MotivoDevolucao motivo, LocalDateTime registradaEm, DestinacaoDevolucao destinacao,
			LocalDateTime destinadaEm) {
		notNull(id, "O id da devolução não pode ser nulo");
		notNull(venda, "Informe a venda");
		notNull(sku, "Informe o SKU devolvido");
		notNull(lote, "Informe o lote devolvido");
		isTrue(quantidade > 0, "A quantidade devolvida deve ser maior que zero");
		notNull(motivo, "Informe o motivo da devolução");
		notNull(registradaEm, "A data da devolução não pode ser nula");
		isTrue((destinacao == null) == (destinadaEm == null), "A destinação e a data da destinação andam juntas");
		this.id = id;
		this.venda = venda;
		this.sku = sku;
		this.lote = lote;
		this.quantidade = quantidade;
		this.motivo = motivo;
		this.registradaEm = registradaEm;
		this.destinacao = destinacao;
		this.destinadaEm = destinadaEm;
	}

	public DevolucaoDeClienteDestinada definirDestinacao(DestinacaoDevolucao destinacao, LocalDateTime agora) {
		validState(this.destinacao == null, "A destinação da devolução já foi definida");
		notNull(destinacao, "Escolha a destinação da devolução");
		notNull(agora, "A data da destinação não pode ser nula");
		this.destinacao = destinacao;
		this.destinadaEm = agora;
		return new DevolucaoDeClienteDestinada(venda, sku, lote, quantidade, destinacao, agora);
	}

	public boolean aguardandoDestinacao() {
		return destinacao == null;
	}

	public DevolucaoDeClienteId getId() {
		return id;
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

	public MotivoDevolucao getMotivo() {
		return motivo;
	}

	public LocalDateTime getRegistradaEm() {
		return registradaEm;
	}

	/** Destinação; nula enquanto o gerente não decidir. */
	public DestinacaoDevolucao getDestinacao() {
		return destinacao;
	}

	public LocalDateTime getDestinadaEm() {
		return destinadaEm;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof DevolucaoDeCliente outra && id.equals(outra.id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return id.toString();
	}
}
