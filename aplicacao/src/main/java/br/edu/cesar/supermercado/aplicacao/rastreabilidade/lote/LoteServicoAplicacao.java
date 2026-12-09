package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteServico;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.MotivoPerda;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.SituacaoLote;

public class LoteServicoAplicacao {
	private final LoteServico loteServico;
	private final LoteRepositorioAplicacao repositorio;
	private final Clock relogio;

	public LoteServicoAplicacao(LoteServico loteServico, LoteRepositorioAplicacao repositorio, Clock relogio) {
		notNull(loteServico, "O serviço de lotes não pode ser nulo");
		notNull(repositorio, "O repositório não pode ser nulo");
		notNull(relogio, "O relógio não pode ser nulo");
		this.loteServico = loteServico;
		this.repositorio = repositorio;
		this.relogio = relogio;
	}

	@Transactional
	public LoteId registrar(SkuId sku, String numero, LocalDate validade, int quantidade) {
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
