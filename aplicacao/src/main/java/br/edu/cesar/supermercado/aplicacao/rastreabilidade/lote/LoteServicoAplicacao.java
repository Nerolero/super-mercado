package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.dominio.compartilhado.DestinacaoDevolucao;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinoFinal;
import br.edu.cesar.supermercado.dominio.compartilhado.DevolucaoAoCdEnviada;
import br.edu.cesar.supermercado.dominio.compartilhado.DevolucaoDeClienteDestinada;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.RecallEncerrado;
import br.edu.cesar.supermercado.dominio.compartilhado.RecallRegistrado;
import br.edu.cesar.supermercado.dominio.compartilhado.SellOutRegistrado;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteServico;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.MotivoPerda;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.SituacaoLote;

public class LoteServicoAplicacao {
	private final LoteServico loteServico;
	private final LoteRepositorioAplicacao repositorio;
	private final Clock relogio;
	private final ConsultaDeSkuExistente skus;

	public LoteServicoAplicacao(LoteServico loteServico, LoteRepositorioAplicacao repositorio, Clock relogio,
			EventoBarramento barramento, ConsultaDeSkuExistente skus) {
		notNull(loteServico, "O serviço de lotes não pode ser nulo");
		notNull(repositorio, "O repositório não pode ser nulo");
		notNull(relogio, "O relógio não pode ser nulo");
		notNull(barramento, "O barramento de eventos não pode ser nulo");
		notNull(skus, "A consulta de SKUs não pode ser nula");
		this.loteServico = loteServico;
		this.repositorio = repositorio;
		this.relogio = relogio;
		this.skus = skus;
		// Pattern: Observer — o Lote reage aos eventos de Vendas, Recall e Devoluções (D60, D62)
		barramento.adicionar(this::tratarSellOutRegistrado);
		barramento.adicionar(this::tratarRecallRegistrado);
		barramento.adicionar(this::tratarRecallEncerrado);
		barramento.adicionar(this::tratarDevolucaoAoCdEnviada);
		barramento.adicionar(this::tratarDevolucaoDeClienteDestinada);
	}

	// Os tratadores rodam na transação de quem publicou o evento (o barramento é síncrono): this:: não passa
	// pelo proxy do Spring, então a fronteira @Transactional é a do comando publicador (D83).

	/** Venda fechada: baixa de cada item no lote de onde saiu. */
	public void tratarSellOutRegistrado(SellOutRegistrado evento) {
		evento.getItens().forEach(item -> loteServico.darBaixa(item.getLote(), item.getQuantidade()));
	}

	/** Recall registrado: os lotes afetados entram em quarentena. */
	public void tratarRecallRegistrado(RecallRegistrado evento) {
		evento.getLotes().forEach(loteServico::colocarEmQuarentena);
	}

	/** Recall encerrado: DESTRUICAO descarta os lotes; DEVOLUCAO_AO_CD os mantém em quarentena até o envio (D60). */
	public void tratarRecallEncerrado(RecallEncerrado evento) {
		if (evento.getDestinoFinal() == DestinoFinal.DESTRUICAO) {
			evento.getLotes().forEach(loteServico::descartar);
		}
	}

	/** Devolução ao CD enviada: as unidades saem dos lotes; o lote que zera fica DEVOLVIDO. */
	public void tratarDevolucaoAoCdEnviada(DevolucaoAoCdEnviada evento) {
		evento.getItens().forEach(item -> loteServico.devolverAoCd(item.getLote(), item.getQuantidade()));
	}

	/** Devolução de cliente: RETORNAR_AO_ESTOQUE devolve as unidades ao lote; AVARIA não volta ao estoque (D60). */
	public void tratarDevolucaoDeClienteDestinada(DevolucaoDeClienteDestinada evento) {
		if (evento.getDestinacao() == DestinacaoDevolucao.RETORNAR_AO_ESTOQUE) {
			loteServico.retornarAoEstoque(evento.getLote(), evento.getQuantidade());
		}
	}

	@Transactional
	public LoteId registrar(SkuId sku, String numero, LocalDate validade, int quantidade) {
		notNull(sku, "O SKU do lote não pode ser nulo");
		validState(skus.existe(sku), "SKU não encontrado");
		validState(skus.ativo(sku), "SKU inativo");
		return loteServico.registrar(sku, numero, validade, quantidade);
	}

	@Transactional
	public void ajustarQuantidade(LoteId lote, int quantidadeContada) {
		loteServico.ajustarQuantidade(lote, quantidadeContada);
	}

	@Transactional
	public void baixarPorPerda(LoteId lote, int quantidade, MotivoPerda motivo) {
		loteServico.baixarPorPerda(lote, quantidade, motivo);
	}

	public List<MovimentacaoDeLoteResumo> pesquisarMovimentacoes(String lote) {
		notBlank(lote, "O id do lote não pode ser vazio");
		return repositorio.pesquisarMovimentacoes(lote);
	}

	public List<LoteResumo> pesquisarResumos(String sku) {
		notBlank(sku, "O SKU não pode ser vazio");
		return repositorio.pesquisarResumos(sku, LocalDate.now(relogio));
	}

	/** Lotes ATIVOS na ordem FEFO, percorridos pelo iterador da OrdemDeSaida (padrão Iterator). */
	public List<LoteResumo> pesquisarOrdemDeSaida(SkuId sku) {
		var resumos = new ArrayList<LoteResumo>();
		for (var lote : loteServico.ordemDeSaida(sku)) {
			resumos.add(new LoteAtivoResumo(lote));
		}
		return resumos;
	}

	// Classe (não record) para o JSON só ter os getters do resumo, nunca o agregado.
	private static class LoteAtivoResumo implements LoteResumo {
		private final Lote lote;

		LoteAtivoResumo(Lote lote) {
			this.lote = lote;
		}

		@Override
		public String getId() {
			return lote.getId().getValor();
		}

		@Override
		public String getNumero() {
			return lote.getNumero();
		}

		@Override
		public String getSku() {
			return lote.getSku().getValor();
		}

		@Override
		public LocalDate getValidade() {
			return lote.getValidade();
		}

		@Override
		public int getQuantidade() {
			return lote.getQuantidade();
		}

		@Override
		public String getSituacao() {
			return SituacaoLote.ATIVO.name();
		}
	}
}
