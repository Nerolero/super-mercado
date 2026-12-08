package br.edu.cesar.supermercado.aplicacao.auditoria;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Histórico de execuções de regra do Motor EDR (dono: William). A Auditoria só exibe (docs/dominio.md P2b). Até
 * o William publicar o histórico, a infraestrutura usa uma implementação em memória.
 */
public interface AuditoriaRepositorioAplicacao {
	/** Execuções no período [inicio, fim), mais recentes primeiro. */
	List<ExecucaoDeRegraResumo> pesquisarExecucoes(LocalDateTime inicio, LocalDateTime fim);
}
