package br.edu.cesar.supermercado.dominio.comercial.promocao;

import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Gerenciar Promoções (William): criar, editar e encerrar. O teto da cooperativa é verificado na Promocao. */
public class PromocaoServico {
	private final PromocaoRepositorio repositorio;

	public PromocaoServico(PromocaoRepositorio repositorio) {
		notNull(repositorio, "O repositório de promoções não pode ser nulo");
		this.repositorio = repositorio;
	}

	public PromocaoId criar(String nome, AlvoPromocao alvo, SkuId sku, LoteId lote, BigDecimal percentual,
			LocalDate inicio, LocalDate fim) {
		var promocao = new Promocao(new PromocaoId(UUID.randomUUID().toString()), nome, alvo, sku, lote, percentual,
				inicio, fim, SituacaoPromocao.ATIVA);
		verificarConflito(promocao);
		repositorio.salvar(promocao);
		return promocao.getId();
	}

	public void editar(PromocaoId id, String nome, BigDecimal percentual, LocalDate inicio, LocalDate fim) {
		var promocao = obter(id);
		promocao.editar(nome, percentual, inicio, fim);
		verificarConflito(promocao);
		repositorio.salvar(promocao);
	}

	public void encerrar(PromocaoId id) {
		var promocao = obter(id);
		promocao.encerrar();
		repositorio.salvar(promocao);
	}

	// D90: no máximo uma promoção ativa por alvo no mesmo período, para o preço final ser previsível
	private void verificarConflito(Promocao nova) {
		var conflito = repositorio.pesquisarAtivas(nova.getSku()).stream()
				.filter(outra -> !outra.getId().equals(nova.getId()))
				.anyMatch(outra -> outra.conflitaCom(nova.getAlvo(), nova.getSku(), nova.getLote(), nova.getInicio(),
						nova.getFim()));
		if (conflito) {
			throw new IllegalStateException("Já existe uma promoção ativa para este alvo nesse período");
		}
	}

	private Promocao obter(PromocaoId id) {
		notNull(id, "O id da promoção não pode ser nulo");
		return repositorio.obter(id).orElseThrow(() -> new IllegalStateException("Promoção não encontrada"));
	}
}
