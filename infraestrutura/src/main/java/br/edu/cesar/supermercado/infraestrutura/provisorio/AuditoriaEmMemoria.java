package br.edu.cesar.supermercado.infraestrutura.provisorio;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.aplicacao.auditoria.AuditoriaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.auditoria.ExecucaoDeRegraResumo;

/**
 * PROVISÓRIO até o Motor EDR (William) gravar as execuções de regra: a tela de Auditoria fica vazia. A versão real
 * lê a tabela de execuções do William.
 */
@Component
class AuditoriaEmMemoria implements AuditoriaRepositorioAplicacao {
	@Override
	public List<ExecucaoDeRegraResumo> pesquisarExecucoes(LocalDateTime inicio, LocalDateTime fim) {
		return List.of();
	}
}
