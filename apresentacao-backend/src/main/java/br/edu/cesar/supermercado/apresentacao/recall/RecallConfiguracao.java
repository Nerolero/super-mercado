package br.edu.cesar.supermercado.apresentacao.recall;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallServicoAplicacao;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.ConsultaDeLotesDoSku;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallServico;

/** Monta o Recall (Tomás), pacote recall do contexto Rastreabilidade. */
@Configuration
class RecallConfiguracao {
	@Bean
	RecallServico recallServico(RecallRepositorio repositorio, ConsultaDeLotesDoSku lotes,
			EventoBarramento barramento) {
		return new RecallServico(repositorio, lotes, barramento);
	}

	@Bean
	RecallServicoAplicacao recallServicoAplicacao(RecallServico servico, RecallRepositorioAplicacao repositorio,
			ConsultaDeLotesDoSku lotes) {
		return new RecallServicoAplicacao(servico, repositorio, lotes, Clock.systemDefaultZone());
	}
}
