package br.edu.cesar.supermercado.apresentacao.rastreabilidade;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallServicoAplicacao;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteServico;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.ConsultaDeLotesDoSku;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallServico;

/** Monta o contexto Rastreabilidade: Lotes (Luís) e Recall (Tomás). */
@Configuration
class RastreabilidadeConfiguracao {
	@Bean
	LoteServico loteServico(LoteRepositorio repositorio, Clock relogio) {
		return new LoteServico(repositorio, relogio);
	}

	@Bean
	LoteServicoAplicacao loteServicoAplicacao(LoteServico loteServico, LoteRepositorioAplicacao repositorio,
			Clock relogio) {
		return new LoteServicoAplicacao(loteServico, repositorio, relogio);
	}

	// Recall (Tomás)
	@Bean
	RecallServico recallServico(RecallRepositorio repositorio, ConsultaDeLotesDoSku lotes,
			EventoBarramento barramento) {
		return new RecallServico(repositorio, lotes, barramento);
	}

	@Bean
	RecallServicoAplicacao recallServicoAplicacao(RecallServico servico, RecallRepositorioAplicacao repositorio,
			ConsultaDeLotesDoSku lotes, Clock relogio) {
		return new RecallServicoAplicacao(servico, repositorio, lotes, relogio);
	}
}
