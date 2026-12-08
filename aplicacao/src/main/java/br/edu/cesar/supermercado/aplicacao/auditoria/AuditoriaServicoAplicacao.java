package br.edu.cesar.supermercado.aplicacao.auditoria;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;
import java.util.List;

/** Auditoria do EDR: leitura do histórico de execuções de regra por período. */
public class AuditoriaServicoAplicacao {
	private final AuditoriaRepositorioAplicacao repositorio;

	public AuditoriaServicoAplicacao(AuditoriaRepositorioAplicacao repositorio) {
		notNull(repositorio, "O repositório da auditoria não pode ser nulo");
		this.repositorio = repositorio;
	}

	public List<ExecucaoDeRegraResumo> pesquisar(LocalDate inicio, LocalDate fim) {
		notNull(inicio, "Informe o início do período");
		notNull(fim, "Informe o fim do período");
		isTrue(!inicio.isAfter(fim), "O início do período não pode ser depois do fim");
		return repositorio.pesquisarExecucoes(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
	}
}
