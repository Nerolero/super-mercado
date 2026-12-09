package br.edu.cesar.supermercado.aplicacao.comercial;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.dominio.comercial.preco.PrecoServico;
import br.edu.cesar.supermercado.dominio.comercial.promocao.AlvoPromocao;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoId;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoServico;
import br.edu.cesar.supermercado.dominio.comercial.promocao.TetoDeDesconto;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

public class PromocaoServicoAplicacao {
	private final PromocaoServico promocaoServico;
	private final PrecoServico precoServico;
	private final PromocaoRepositorioAplicacao repositorio;
	private final Clock relogio;

	public PromocaoServicoAplicacao(PromocaoServico promocaoServico, PrecoServico precoServico,
			PromocaoRepositorioAplicacao repositorio, Clock relogio) {
		notNull(promocaoServico, "O serviço de promoções não pode ser nulo");
		notNull(precoServico, "O serviço de preços não pode ser nulo");
		notNull(repositorio, "O repositório não pode ser nulo");
		notNull(relogio, "O relógio não pode ser nulo");
		this.promocaoServico = promocaoServico;
		this.precoServico = precoServico;
		this.repositorio = repositorio;
		this.relogio = relogio;
	}

	@Transactional
	public PromocaoId criar(String nome, AlvoPromocao alvo, SkuId sku, LoteId lote, BigDecimal percentual,
			LocalDate inicio, LocalDate fim) {
		return promocaoServico.criar(nome, alvo, sku, lote, percentual, inicio, fim);
	}

	@Transactional
	public void editar(PromocaoId id, String nome, BigDecimal percentual, LocalDate inicio, LocalDate fim) {
		promocaoServico.editar(id, nome, percentual, inicio, fim);
	}

	@Transactional
	public void encerrar(PromocaoId id) {
		promocaoServico.encerrar(id);
	}

	public List<PromocaoResumo> pesquisarResumos(String situacao) {
		return repositorio.pesquisarResumos(situacao == null || situacao.isBlank() ? null : situacao.trim());
	}

	public Optional<PromocaoResumo> obterResumo(String id) {
		notBlank(id, "O id da promoção não pode ser vazio");
		return repositorio.obterResumo(id);
	}

	/** Preço final do SKU vendido do lote no dia (hoje quando o dia não é informado). */
	public PrecoResumo precoFinal(SkuId sku, LoteId lote, LocalDate dia) {
		var preco = precoServico.precoFinal(sku, lote, dia == null ? LocalDate.now(relogio) : dia);
		return new PrecoResumo(preco.getValor(), preco.getDescricao());
	}

	public BigDecimal tetoDeDesconto() {
		return TetoDeDesconto.DA_COOPERATIVA;
	}

	public LocalDate hoje() {
		return LocalDate.now(relogio);
	}
}
