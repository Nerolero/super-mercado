package br.edu.cesar.supermercado.aplicacao.motoredr;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SellOutRegistrado;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Condicao;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Fato;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Gatilho;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrId;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrServico;
import br.edu.cesar.supermercado.dominio.motoredr.regra.ResultadoDoTeste;
import br.edu.cesar.supermercado.dominio.motoredr.regra.TipoConsequencia;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;

/**
 * Motor EDR / Regras (William). Além dos comandos da tela, observa o {@code SellOutRegistrado} do PDV e monta o
 * {@link Fato} de cada item (tags do SKU, estoque e validade do lote) para o Motor avaliar as regras ativas.
 */
public class RegraEdrServicoAplicacao {
	private final RegraEdrServico regraServico;
	private final RegraEdrRepositorioAplicacao repositorio;
	private final SkuRepositorio skus;
	private final LoteRepositorio lotes;
	private final Clock relogio;

	public RegraEdrServicoAplicacao(RegraEdrServico regraServico, RegraEdrRepositorioAplicacao repositorio,
			SkuRepositorio skus, LoteRepositorio lotes, Clock relogio, EventoBarramento barramento) {
		notNull(regraServico, "O serviço de regras não pode ser nulo");
		notNull(repositorio, "O repositório não pode ser nulo");
		notNull(skus, "O repositório de SKUs não pode ser nulo");
		notNull(lotes, "O repositório de lotes não pode ser nulo");
		notNull(relogio, "O relógio não pode ser nulo");
		notNull(barramento, "O barramento de eventos não pode ser nulo");
		this.regraServico = regraServico;
		this.repositorio = repositorio;
		this.skus = skus;
		this.lotes = lotes;
		this.relogio = relogio;
		// Pattern: Observer — o Motor observa o sell-out publicado pelo PDV
		barramento.adicionar(this::tratarSellOutRegistrado);
	}

	@Transactional
	public RegraEdrId criar(String nome, Gatilho gatilho, List<Condicao> condicoes, TipoConsequencia consequencia) {
		return regraServico.criar(nome, gatilho, condicoes, consequencia);
	}

	@Transactional
	public void editar(RegraEdrId id, String nome, Gatilho gatilho, List<Condicao> condicoes,
			TipoConsequencia consequencia) {
		regraServico.editar(id, nome, gatilho, condicoes, consequencia);
	}

	@Transactional
	public void ativar(RegraEdrId id) {
		regraServico.ativar(id);
	}

	@Transactional
	public void desativar(RegraEdrId id) {
		regraServico.desativar(id);
	}

	/**
	 * Teste com um evento de exemplo: nada é executado nem gravado. O que não for informado (tags, estoque, dias para
	 * vencer) vem do SKU e do lote reais.
	 */
	public ResultadoDoTeste testar(RegraEdrId id, SkuId sku, LoteId lote, List<String> tags, Integer estoque,
			Integer diasParaVencer) {
		var regra = obterResumo(id.getValor()).orElseThrow(() -> new IllegalStateException("Regra não encontrada"));
		var real = fato(Gatilho.valueOf(regra.gatilho()), sku, lote);
		var fato = new Fato(real.getGatilho(), sku, lote, tags == null || tags.isEmpty() ? real.getTags() : tags,
				estoque == null ? real.getEstoqueDisponivel() : estoque,
				diasParaVencer == null ? real.getDiasParaVencer() : diasParaVencer);
		return regraServico.testar(id, fato);
	}

	public List<RegraEdrResumo> pesquisarResumos(String situacao) {
		return repositorio.pesquisarResumos(situacao == null || situacao.isBlank() ? null : situacao.trim());
	}

	public Optional<RegraEdrResumo> obterResumo(String id) {
		notBlank(id, "O id da regra não pode ser vazio");
		return repositorio.obterResumo(id);
	}

	public List<NotificacaoResumo> pesquisarNotificacoes() {
		return repositorio.pesquisarNotificacoes(20);
	}

	/**
	 * Roda na transação de quem publicou (barramento síncrono, D83): a venda, a baixa no lote e as execuções do Motor
	 * são gravadas juntas. Como a ordem dos observadores não é garantida, o estoque lido pode ser o de antes ou o de
	 * depois da baixa deste item (D94).
	 */
	public void tratarSellOutRegistrado(SellOutRegistrado evento) {
		for (var item : evento.getItens()) {
			regraServico.avaliar(fato(Gatilho.SELL_OUT_REGISTRADO, item.getSku(), item.getLote()));
		}
	}

	/** Monta o fato de um SKU/lote com o que o sistema sabe agora (tags do Catálogo, estoque e validade do lote). */
	public Fato fato(Gatilho gatilho, SkuId sku, LoteId lote) {
		var tags = skus.obter(sku).map(s -> s.getTags().stream().map(TagId::getValor).toList()).orElse(List.of());
		Optional<Lote> dadosDoLote = lote == null ? Optional.empty() : lotes.obter(lote);
		var estoque = dadosDoLote.map(Lote::getQuantidade).orElse(null);
		var dias = dadosDoLote.map(l -> (int) ChronoUnit.DAYS.between(LocalDate.now(relogio), l.getValidade()))
				.orElse(null);
		return new Fato(gatilho, sku, lote, tags, estoque, dias);
	}
}
