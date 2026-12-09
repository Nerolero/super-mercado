package br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall;

import static org.apache.commons.lang3.Validate.notNull;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.ConsultaDeLotesDoSku;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinoFinal;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.OrigemRecall;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallServico;

/** Gerenciar Recall. */
public class RecallServicoAplicacao {
	private final RecallServico servico;
	private final RecallRepositorioAplicacao repositorio;
	private final ConsultaDeLotesDoSku lotes;
	private final Clock relogio;

	public RecallServicoAplicacao(RecallServico servico, RecallRepositorioAplicacao repositorio,
			ConsultaDeLotesDoSku lotes, Clock relogio) {
		notNull(servico, "O serviço de recall não pode ser nulo");
		notNull(repositorio, "O repositório de consulta de recalls não pode ser nulo");
		notNull(lotes, "A consulta de lotes não pode ser nula");
		notNull(relogio, "O relógio não pode ser nulo");
		this.servico = servico;
		this.repositorio = repositorio;
		this.lotes = lotes;
		this.relogio = relogio;
	}

	@Transactional
	public void registrar(String numero, String origem, String sku, String motivo, List<String> lotesEscolhidos) {
		notNull(numero, "Informe o número do recall");
		notNull(origem, "Informe a origem do recall");
		notNull(sku, "Informe o SKU do recall");
		var escolhidos = lotesEscolhidos == null ? List.<LoteId>of()
				: lotesEscolhidos.stream().map(LoteId::new).toList();
		servico.registrar(new RecallId(numero), OrigemRecall.valueOf(origem), new SkuId(sku), motivo, escolhidos,
				agora());
	}

	@Transactional
	public void registrarRecolhimento(String recall, String lote, int quantidade) {
		notNull(lote, "Informe o lote recolhido");
		servico.registrarRecolhimento(new RecallId(recall), new LoteId(lote), quantidade);
	}

	@Transactional
	public void definirDestino(String recall, String destino) {
		notNull(destino, "Escolha o destino final");
		servico.definirDestino(new RecallId(recall), DestinoFinal.valueOf(destino));
	}

	@Transactional
	public void encerrar(String recall) {
		servico.encerrar(new RecallId(recall), agora());
	}

	public List<RecallResumo> pesquisar() {
		return repositorio.pesquisarResumos();
	}

	public List<LoteDoSkuResumo> pesquisarLotesDoSku(String sku) {
		notNull(sku, "Informe o SKU");
		return lotes.pesquisarPorSku(new SkuId(sku)).stream().map(
				lote -> new LoteDoSkuResumo(lote.id().getValor(), lote.numero(), lote.validade(), lote.quantidade()))
				.toList();
	}

	private LocalDateTime agora() {
		return LocalDateTime.now(relogio);
	}
}
