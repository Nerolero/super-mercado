package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.DevolucaoAoCdEnviada;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;

/**
 * Devolução ao CD (raiz do agregado, B2B): retorno ao CD de lotes em quarentena ou avariados.
 * INV-DEVCD-1 A situação só avança: ABERTA → ENVIADA_AO_CD → CONCLUIDA.
 * INV-DEVCD-2 O envio gera a Guia de Devolução e publica DevolucaoAoCdEnviada.
 */
public class DevolucaoAoCd {
	private final DevolucaoAoCdId id;
	private final String motivo;
	private final List<ItemDevolucaoAoCd> itens;
	private final LocalDateTime abertura;
	private SituacaoDevolucaoAoCd situacao;
	private GuiaDeDevolucao guia;
	private LocalDateTime conclusao;

	/** Abre uma devolução ao CD nova. */
	public DevolucaoAoCd(DevolucaoAoCdId id, String motivo, List<ItemDevolucaoAoCd> itens, LocalDateTime abertura) {
		this(id, motivo, itens, abertura, SituacaoDevolucaoAoCd.ABERTA, null, null);
	}

	/** Reconstrói uma devolução ao CD já existente (repositório). */
	public DevolucaoAoCd(DevolucaoAoCdId id, String motivo, List<ItemDevolucaoAoCd> itens, LocalDateTime abertura,
			SituacaoDevolucaoAoCd situacao, GuiaDeDevolucao guia, LocalDateTime conclusao) {
		notNull(id, "O id da devolução ao CD não pode ser nulo");
		notBlank(motivo, "Informe o motivo da devolução ao CD");
		notEmpty(itens, "Escolha ao menos um lote");
		isTrue(itens.stream().map(ItemDevolucaoAoCd::getLote).distinct().count() == itens.size(),
				"O mesmo lote foi escolhido mais de uma vez");
		notNull(abertura, "A data de abertura não pode ser nula");
		notNull(situacao, "A situação não pode ser nula");
		isTrue((situacao == SituacaoDevolucaoAoCd.ABERTA) == (guia == null),
				"Só a devolução enviada ao CD tem guia de devolução");
		isTrue((situacao == SituacaoDevolucaoAoCd.CONCLUIDA) == (conclusao != null),
				"Só a devolução concluída tem data de conclusão");
		this.id = id;
		this.motivo = motivo.trim();
		this.itens = List.copyOf(itens);
		this.abertura = abertura;
		this.situacao = situacao;
		this.guia = guia;
		this.conclusao = conclusao;
	}

	public DevolucaoAoCdEnviada enviar(LocalDateTime agora) {
		notNull(agora, "A data do envio não pode ser nula");
		validState(situacao == SituacaoDevolucaoAoCd.ABERTA, "A devolução ao CD já foi enviada");
		guia = new GuiaDeDevolucao("GD-" + id.getValor(), agora.toLocalDate());
		situacao = SituacaoDevolucaoAoCd.ENVIADA_AO_CD;
		var enviados = itens.stream().map(item -> new DevolucaoAoCdEnviada.Item(item.getLote(), item.getQuantidade()))
				.toList();
		return new DevolucaoAoCdEnviada(guia.getNumero(), enviados, agora);
	}

	/** O CD confirmou o recebimento. */
	public void concluir(LocalDateTime agora) {
		notNull(agora, "A data da conclusão não pode ser nula");
		validState(situacao != SituacaoDevolucaoAoCd.ABERTA, "Envie a devolução ao CD antes de concluir");
		validState(situacao != SituacaoDevolucaoAoCd.CONCLUIDA, "A devolução ao CD já foi concluída");
		situacao = SituacaoDevolucaoAoCd.CONCLUIDA;
		conclusao = agora;
	}

	public boolean temLote(LoteId lote) {
		return itens.stream().anyMatch(item -> item.getLote().equals(lote));
	}

	public int getQuantidadeTotal() {
		return itens.stream().mapToInt(ItemDevolucaoAoCd::getQuantidade).sum();
	}

	public DevolucaoAoCdId getId() {
		return id;
	}

	public String getMotivo() {
		return motivo;
	}

	public List<ItemDevolucaoAoCd> getItens() {
		return Collections.unmodifiableList(itens);
	}

	public LocalDateTime getAbertura() {
		return abertura;
	}

	public SituacaoDevolucaoAoCd getSituacao() {
		return situacao;
	}

	/** Guia de Devolução; nula enquanto a devolução não for enviada. */
	public GuiaDeDevolucao getGuia() {
		return guia;
	}

	public LocalDateTime getConclusao() {
		return conclusao;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof DevolucaoAoCd outra && id.equals(outra.id);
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
