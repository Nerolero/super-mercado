package br.edu.cesar.supermercado.dominio.motoredr.regra;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;

/** Registro de que uma regra disparou: quando, qual evento e o que foi feito. Lido pela Auditoria do EDR. */
public class ExecucaoDeRegra {
	private final String id;
	private final RegraEdrId regra;
	private final String nomeDaRegra;
	private final Gatilho gatilho;
	private final String evento;
	private final String consequencia;
	private final LocalDateTime dataHora;

	public ExecucaoDeRegra(String id, RegraEdrId regra, String nomeDaRegra, Gatilho gatilho, String evento,
			String consequencia, LocalDateTime dataHora) {
		notBlank(id, "O id da execução não pode ser vazio");
		notNull(regra, "A regra não pode ser nula");
		notBlank(nomeDaRegra, "O nome da regra não pode ser vazio");
		notNull(gatilho, "O gatilho não pode ser nulo");
		notBlank(evento, "O evento não pode ser vazio");
		notBlank(consequencia, "A consequência não pode ser vazia");
		notNull(dataHora, "A data da execução não pode ser nula");
		this.id = id;
		this.regra = regra;
		this.nomeDaRegra = nomeDaRegra;
		this.gatilho = gatilho;
		this.evento = evento;
		this.consequencia = consequencia;
		this.dataHora = dataHora;
	}

	public String getId() {
		return id;
	}

	public RegraEdrId getRegra() {
		return regra;
	}

	public String getNomeDaRegra() {
		return nomeDaRegra;
	}

	public Gatilho getGatilho() {
		return gatilho;
	}

	public String getEvento() {
		return evento;
	}

	public String getConsequencia() {
		return consequencia;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}
}
