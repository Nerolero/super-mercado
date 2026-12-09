package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notNull;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.ConsultaDeLotesParaDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.LoteParaDevolucao;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.SituacaoLote;

/** Traduz o Lote (Rastreabilidade) para o que a devolução ao CD precisa: SKU, quantidade e se está em quarentena. */
public class LoteParaDevolucaoAdaptador implements ConsultaDeLotesParaDevolucao {
	private final LoteRepositorio lotes;

	public LoteParaDevolucaoAdaptador(LoteRepositorio lotes) {
		notNull(lotes, "O repositório de lotes não pode ser nulo");
		this.lotes = lotes;
	}

	@Override
	public Optional<LoteParaDevolucao> obter(LoteId lote) {
		return lotes.obter(lote).map(LoteParaDevolucaoAdaptador::paraDevolucao);
	}

	/** Lotes em quarentena que ainda têm unidades para enviar ao CD. */
	@Override
	public List<LoteParaDevolucao> pesquisarEmQuarentena() {
		return lotes.pesquisarEmQuarentena().stream().filter(lote -> lote.getQuantidade() > 0)
				.map(LoteParaDevolucaoAdaptador::paraDevolucao).toList();
	}

	private static LoteParaDevolucao paraDevolucao(Lote lote) {
		return new LoteParaDevolucao(lote.getId(), lote.getSku(), lote.getNumero(), lote.getQuantidade(),
				lote.getSituacaoRegistrada() == SituacaoLote.EM_QUARENTENA);
	}
}
