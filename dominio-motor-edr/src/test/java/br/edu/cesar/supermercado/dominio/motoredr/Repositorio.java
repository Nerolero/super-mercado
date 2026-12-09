package br.edu.cesar.supermercado.dominio.motoredr;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.motoredr.regra.ExecucaoDeRegra;
import br.edu.cesar.supermercado.dominio.motoredr.regra.ExecucaoDeRegraRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Gatilho;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Notificacao;
import br.edu.cesar.supermercado.dominio.motoredr.regra.NotificacaoRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdr;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrId;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.SituacaoRegra;

/** Repositório em memória dos testes BDD do Motor EDR. */
public class Repositorio implements RegraEdrRepositorio, ExecucaoDeRegraRepositorio, NotificacaoRepositorio {
	private final Map<RegraEdrId, RegraEdr> regras = new LinkedHashMap<>();
	public final List<ExecucaoDeRegra> execucoes = new ArrayList<>();
	public final List<Notificacao> notificacoes = new ArrayList<>();

	@Override
	public void salvar(RegraEdr regra) {
		regras.put(regra.getId(), regra);
	}

	@Override
	public Optional<RegraEdr> obter(RegraEdrId id) {
		return Optional.ofNullable(regras.get(id));
	}

	@Override
	public List<RegraEdr> pesquisarAtivas(Gatilho gatilho) {
		return regras.values().stream()
				.filter(r -> r.getGatilho() == gatilho && r.getSituacao() == SituacaoRegra.ATIVA).toList();
	}

	public Optional<RegraEdr> obterPorNome(String nome) {
		return regras.values().stream().filter(r -> r.getNome().equals(nome)).findFirst();
	}

	@Override
	public void salvar(ExecucaoDeRegra execucao) {
		execucoes.add(execucao);
	}

	@Override
	public void salvar(Notificacao notificacao) {
		notificacoes.add(notificacao);
	}
}
