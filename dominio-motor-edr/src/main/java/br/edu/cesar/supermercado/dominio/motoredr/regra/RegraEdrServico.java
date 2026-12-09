package br.edu.cesar.supermercado.dominio.motoredr.regra;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Motor EDR / Regras (William): cria, edita, ativa e desativa regras; testa uma regra contra um evento de exemplo;
 * e avalia um evento real, disparando as consequências das regras ativas atendidas e gravando cada execução.
 */
public class RegraEdrServico {
	private final RegraEdrRepositorio regras;
	private final ExecucaoDeRegraRepositorio execucoes;
	private final Map<TipoConsequencia, Consequencia> consequencias = new EnumMap<>(TipoConsequencia.class);
	private final Clock relogio;

	public RegraEdrServico(RegraEdrRepositorio regras, ExecucaoDeRegraRepositorio execucoes,
			List<Consequencia> consequencias, Clock relogio) {
		notNull(regras, "O repositório de regras não pode ser nulo");
		notNull(execucoes, "O repositório de execuções não pode ser nulo");
		notEmpty(consequencias, "Informe as consequências");
		notNull(relogio, "O relógio não pode ser nulo");
		this.regras = regras;
		this.execucoes = execucoes;
		consequencias.forEach(consequencia -> this.consequencias.put(consequencia.getTipo(), consequencia));
		isTrue(this.consequencias.size() == TipoConsequencia.values().length, "Falta estratégia para alguma consequência");
		this.relogio = relogio;
	}

	public RegraEdrId criar(String nome, Gatilho gatilho, List<Condicao> condicoes, TipoConsequencia consequencia) {
		var regra = new RegraEdr(new RegraEdrId(UUID.randomUUID().toString()), nome, gatilho, condicoes, consequencia,
				SituacaoRegra.ATIVA);
		regras.salvar(regra);
		return regra.getId();
	}

	public void editar(RegraEdrId id, String nome, Gatilho gatilho, List<Condicao> condicoes,
			TipoConsequencia consequencia) {
		var regra = obter(id);
		regra.editar(nome, gatilho, condicoes, consequencia);
		regras.salvar(regra);
	}

	public void ativar(RegraEdrId id) {
		var regra = obter(id);
		regra.ativar();
		regras.salvar(regra);
	}

	public void desativar(RegraEdrId id) {
		var regra = obter(id);
		regra.desativar();
		regras.salvar(regra);
	}

	/** Teste da regra (ativa ou não) contra um evento de exemplo, sem executar nada. Usa a estratégia para descrever. */
	public ResultadoDoTeste testar(RegraEdrId id, Fato fato) {
		var regra = obter(id);
		notNull(fato, "Informe o evento");
		isTrue(fato.getGatilho() == regra.getGatilho(), "O evento deve ser do gatilho da regra");
		if (!regra.condicoesAtendidas(fato)) {
			return new ResultadoDoTeste(false, fato.descrever(), null);
		}
		return new ResultadoDoTeste(true, fato.descrever(), estrategia(regra).descrever(regra, fato));
	}

	/** Motor: avalia o evento em todas as regras ativas do gatilho; executa e registra as que disparam. */
	public List<ExecucaoDeRegra> avaliar(Fato fato) {
		notNull(fato, "Informe o evento");
		var agora = LocalDateTime.now(relogio);
		var disparadas = new ArrayList<ExecucaoDeRegra>();
		for (var regra : regras.pesquisarAtivas(fato.getGatilho())) {
			if (regra.disparaCom(fato)) {
				var consequencia = estrategia(regra);
				consequencia.executar(regra, fato, agora);
				var execucao = new ExecucaoDeRegra(UUID.randomUUID().toString(), regra.getId(), regra.getNome(),
						regra.getGatilho(), fato.descrever(), consequencia.descrever(regra, fato), agora);
				execucoes.salvar(execucao);
				disparadas.add(execucao);
			}
		}
		return disparadas;
	}

	// Pattern: Strategy — contexto: escolhe a estratégia pelo tipo guardado na regra
	private Consequencia estrategia(RegraEdr regra) {
		return consequencias.get(regra.getConsequencia());
	}

	private RegraEdr obter(RegraEdrId id) {
		notNull(id, "O id da regra não pode ser nulo");
		return regras.obter(id).orElseThrow(() -> new IllegalStateException("Regra não encontrada"));
	}
}
