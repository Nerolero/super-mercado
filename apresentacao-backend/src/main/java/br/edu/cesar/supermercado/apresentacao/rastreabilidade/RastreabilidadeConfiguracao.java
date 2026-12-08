package br.edu.cesar.supermercado.apresentacao.rastreabilidade;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteServicoAplicacao;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteServico;

/** Monta os Lotes (Luís), pacote lote do contexto Rastreabilidade. */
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
}
