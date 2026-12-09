package br.edu.cesar.supermercado.apresentacao.rastreabilidade;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.ConsultaDeSkuExistente;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteDoSkuAdaptador;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteParaDevolucaoAdaptador;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteParaVendaAdaptador;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallServicoAplicacao;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.ConsultaDeLotesParaDevolucao;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteServico;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.ConsultaDeLotesDoSku;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallServico;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeLotesParaVenda;

/** Monta o contexto Rastreabilidade: Lotes (Luís) e Recall (Tomás). */
@Configuration
class RastreabilidadeConfiguracao {
	@Bean
	LoteServico loteServico(LoteRepositorio repositorio, Clock relogio) {
		return new LoteServico(repositorio, relogio);
	}

	@Bean
	LoteServicoAplicacao loteServicoAplicacao(LoteServico loteServico, LoteRepositorioAplicacao repositorio,
			Clock relogio, EventoBarramento barramento, ConsultaDeSkuExistente skus) {
		return new LoteServicoAplicacao(loteServico, repositorio, relogio, barramento, skus);
	}

	// Portas de Vendas, Recall e Devoluções (Tomás) implementadas sobre o Lote (D81)
	@Bean
	ConsultaDeLotesParaVenda consultaDeLotesParaVenda(LoteServico loteServico) {
		return new LoteParaVendaAdaptador(loteServico);
	}

	@Bean
	ConsultaDeLotesDoSku consultaDeLotesDoSku(LoteServico loteServico) {
		return new LoteDoSkuAdaptador(loteServico);
	}

	@Bean
	ConsultaDeLotesParaDevolucao consultaDeLotesParaDevolucao(LoteRepositorio repositorio) {
		return new LoteParaDevolucaoAdaptador(repositorio);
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
