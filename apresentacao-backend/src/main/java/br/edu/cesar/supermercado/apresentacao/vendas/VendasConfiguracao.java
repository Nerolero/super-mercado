package br.edu.cesar.supermercado.apresentacao.vendas;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.vendas.VendaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.vendas.VendaServicoAplicacao;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeLotesParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDePrecoFinal;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeSkuParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.VendaRepositorio;
import br.edu.cesar.supermercado.dominio.vendas.venda.VendaServico;

/** Monta o contexto Vendas (Tomás): o domínio é Java puro, então os serviços são criados aqui. */
@Configuration
class VendasConfiguracao {
	@Bean
	VendaServico vendaServico(VendaRepositorio repositorio, ConsultaDeSkuParaVenda skus,
			ConsultaDeLotesParaVenda lotes, ConsultaDePrecoFinal precos, EventoBarramento barramento) {
		return new VendaServico(repositorio, skus, lotes, precos, barramento);
	}

	@Bean
	VendaServicoAplicacao vendaServicoAplicacao(VendaServico servico, VendaRepositorioAplicacao repositorio) {
		return new VendaServicoAplicacao(servico, repositorio, Clock.systemDefaultZone());
	}
}
