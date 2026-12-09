package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;

/**
 * Porta para Rastreabilidade (Luís): situação e quantidade dos lotes. Enquanto Rastreabilidade não fica pronta,
 * a infraestrutura usa uma implementação em memória.
 */
public interface ConsultaDeLotesParaDevolucao {
	Optional<LoteParaDevolucao> obter(LoteId lote);

	List<LoteParaDevolucao> pesquisarEmQuarentena();
}
