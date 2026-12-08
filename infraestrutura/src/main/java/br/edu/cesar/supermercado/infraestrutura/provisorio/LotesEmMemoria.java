package br.edu.cesar.supermercado.infraestrutura.provisorio;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.dominio.compartilhado.DestinacaoDevolucao;
import br.edu.cesar.supermercado.dominio.compartilhado.DevolucaoAoCdEnviada;
import br.edu.cesar.supermercado.dominio.compartilhado.DevolucaoDeClienteDestinada;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SellOutRegistrado;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.ConsultaDeLotesParaDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.LoteParaDevolucao;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.ConsultaDeLotesDoSku;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinoFinal;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.LoteDoSku;
import br.edu.cesar.supermercado.dominio.compartilhado.RecallEncerrado;
import br.edu.cesar.supermercado.dominio.compartilhado.RecallRegistrado;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeLotesParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.LoteParaVenda;

/**
 * PROVISÓRIO até a Rastreabilidade (Luís) terminar: lotes de exemplo em memória (somem ao reiniciar) e a reação
 * aos eventos do Tomás, para as telas funcionarem de ponta a ponta. A versão real é do Luís: o Lote, as situações
 * e a baixa de estoque ficam no contexto dele.
 */
@Component
class LotesEmMemoria implements ConsultaDeLotesParaVenda, ConsultaDeLotesDoSku, ConsultaDeLotesParaDevolucao {
	enum Situacao {
		ATIVO, EM_QUARENTENA, DEVOLVIDO, DESCARTADO
	}

	static class Lote {
		final String id;
		final String sku;
		final String numero;
		final LocalDate validade;
		int quantidade;
		Situacao situacao = Situacao.ATIVO;

		Lote(String id, String sku, String numero, LocalDate validade, int quantidade) {
			this.id = id;
			this.sku = sku;
			this.numero = numero;
			this.validade = validade;
			this.quantidade = quantidade;
		}
	}

	private final Map<String, Lote> lotes = new LinkedHashMap<>();

	LotesEmMemoria(EventoBarramento barramento, Clock relogio) {
		var hoje = LocalDate.now(relogio);
		incluir(new Lote("L-001", "SKU-001", "A123", hoje.plusDays(20), 40));
		incluir(new Lote("L-002", "SKU-001", "A124", hoje.plusDays(60), 60));
		incluir(new Lote("L-003", "SKU-002", "B310", hoje.plusDays(200), 25));
		incluir(new Lote("L-004", "SKU-003", "C045", hoje.plusDays(150), 30));
		incluir(new Lote("L-005", "SKU-004", "D777", hoje.plusDays(90), 20));
		incluir(new Lote("L-006", "SKU-005", "E012", hoje.plusDays(5), 24));
		incluir(new Lote("L-007", "SKU-005", "E011", hoje.minusDays(2), 10));
		barramento.adicionar(this::observar);
	}

	private void incluir(Lote lote) {
		lotes.put(lote.id, lote);
	}

	// ------------------------------------------------------------------ portas

	@Override
	public synchronized List<LoteParaVenda> pesquisarOrdemDeSaida(SkuId sku) {
		return lotesDoSku(sku).filter(l -> l.situacao != Situacao.DEVOLVIDO && l.situacao != Situacao.DESCARTADO)
				.sorted(Comparator.comparing(l -> l.validade))
				.map(l -> new LoteParaVenda(new LoteId(l.id), l.validade, l.quantidade, l.situacao == Situacao.ATIVO))
				.toList();
	}

	@Override
	public synchronized List<LoteDoSku> pesquisarPorSku(SkuId sku) {
		return lotesDoSku(sku).filter(l -> l.situacao == Situacao.ATIVO && l.quantidade > 0)
				.sorted(Comparator.comparing(l -> l.validade))
				.map(l -> new LoteDoSku(new LoteId(l.id), l.numero, l.validade, l.quantidade)).toList();
	}

	@Override
	public synchronized Optional<LoteParaDevolucao> obter(LoteId lote) {
		return Optional.ofNullable(lotes.get(lote.getValor())).map(LotesEmMemoria::paraDevolucao);
	}

	@Override
	public synchronized List<LoteParaDevolucao> pesquisarEmQuarentena() {
		return lotes.values().stream().filter(l -> l.situacao == Situacao.EM_QUARENTENA && l.quantidade > 0)
				.map(LotesEmMemoria::paraDevolucao).toList();
	}

	private java.util.stream.Stream<Lote> lotesDoSku(SkuId sku) {
		return lotes.values().stream().filter(l -> l.sku.equals(sku.getValor()));
	}

	private static LoteParaDevolucao paraDevolucao(Lote l) {
		return new LoteParaDevolucao(new LoteId(l.id), new SkuId(l.sku), l.numero, l.quantidade,
				l.situacao == Situacao.EM_QUARENTENA);
	}

	// ------------------------------------------------------------------ eventos

	/** Um único observador para todos os tipos: escolhe pelo tipo do evento. */
	synchronized void observar(Object evento) {
		if (evento instanceof SellOutRegistrado e)
			e.getItens().forEach(i -> lote(i.getLote()).quantidade -= i.getQuantidade());
		else if (evento instanceof RecallRegistrado e)
			e.getLotes().forEach(l -> lote(l).situacao = Situacao.EM_QUARENTENA);
		else if (evento instanceof RecallEncerrado e && e.getDestinoFinal() == DestinoFinal.DESTRUICAO)
			e.getLotes().forEach(l -> {
				var lote = lote(l);
				lote.situacao = Situacao.DESCARTADO;
				lote.quantidade = 0;
			});
		else if (evento instanceof DevolucaoDeClienteDestinada e
				&& e.getDestinacao() == DestinacaoDevolucao.RETORNAR_AO_ESTOQUE)
			lote(e.getLote()).quantidade += e.getQuantidade();
		else if (evento instanceof DevolucaoAoCdEnviada e)
			e.getItens().forEach(i -> {
				var lote = lote(i.getLote());
				lote.quantidade = Math.max(0, lote.quantidade - i.getQuantidade());
				if (lote.quantidade == 0)
					lote.situacao = Situacao.DEVOLVIDO;
			});
	}

	private Lote lote(LoteId id) {
		var lote = lotes.get(id.getValor());
		if (lote == null)
			throw new IllegalStateException("Lote desconhecido: " + id.getValor());
		return lote;
	}
}
