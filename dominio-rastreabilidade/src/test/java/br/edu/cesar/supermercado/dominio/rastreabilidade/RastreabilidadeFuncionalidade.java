package br.edu.cesar.supermercado.dominio.rastreabilidade;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import br.edu.cesar.supermercado.dominio.rastreabilidade.infraestrutura.persistencia.memoria.Repositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteServico;

/** Base dos passos BDD: repositório em memória e serviços com o relógio fixado no dia do cenário (D49). */
public class RastreabilidadeFuncionalidade {
	protected static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	protected final Repositorio repositorio = new Repositorio();
	protected LocalDate hoje;
	protected LoteServico loteServico;

	protected void definirHoje(LocalDate data) {
		hoje = data;
		var zona = ZoneId.systemDefault();
		loteServico = new LoteServico(repositorio, Clock.fixed(data.atStartOfDay(zona).toInstant(), zona));
	}

	protected static LocalDate data(String texto) {
		return LocalDate.parse(texto, DATA);
	}
}
