package br.edu.cesar.supermercado.apresentacao.motoredr;

import java.time.Clock;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.motoredr.RegraEdrRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.motoredr.RegraEdrServicoAplicacao;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.motoredr.regra.CriarSugestaoDeReposicao;
import br.edu.cesar.supermercado.dominio.motoredr.regra.ExecucaoDeRegraRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.NotificacaoRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.NotificarGerente;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrServico;
import br.edu.cesar.supermercado.dominio.motoredr.regra.SugerirPromocao;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;

/** Monta o Motor EDR (William): regras e as três estratégias de consequência (Strategy). */
@Configuration
class MotorEdrConfiguracao {
	@Bean
	RegraEdrServico regraEdrServico(RegraEdrRepositorio regras, ExecucaoDeRegraRepositorio execucoes,
			NotificacaoRepositorio notificacoes, Clock relogio) {
		// Pattern: Strategy — uma estratégia por tipo de consequência
		return new RegraEdrServico(regras, execucoes, List.of(new NotificarGerente(notificacoes),
				new SugerirPromocao(notificacoes), new CriarSugestaoDeReposicao(notificacoes)), relogio);
	}

	@Bean
	RegraEdrServicoAplicacao regraEdrServicoAplicacao(RegraEdrServico regraServico,
			RegraEdrRepositorioAplicacao repositorio, SkuRepositorio skus, LoteRepositorio lotes, Clock relogio,
			EventoBarramento barramento) {
		return new RegraEdrServicoAplicacao(regraServico, repositorio, skus, lotes, relogio, barramento);
	}
}
