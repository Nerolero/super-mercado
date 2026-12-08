package br.edu.cesar.supermercado.apresentacao.devolucoes;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucoesRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucoesServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.devolucoes.VendaOriginalAdaptador;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.ConsultaDeLotesParaDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdRepositorio;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdServico;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.ConsultaDeVendaOriginal;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteRepositorio;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteServico;
import br.edu.cesar.supermercado.dominio.vendas.venda.VendaRepositorio;

/** Monta o contexto Devoluções (Tomás). */
@Configuration
class DevolucoesConfiguracao {
	@Bean
	ConsultaDeVendaOriginal consultaDeVendaOriginal(VendaRepositorio vendas) {
		return new VendaOriginalAdaptador(vendas);
	}

	@Bean
	DevolucaoDeClienteServico devolucaoDeClienteServico(DevolucaoDeClienteRepositorio repositorio,
			ConsultaDeVendaOriginal vendas, EventoBarramento barramento) {
		return new DevolucaoDeClienteServico(repositorio, vendas, barramento);
	}

	@Bean
	DevolucaoAoCdServico devolucaoAoCdServico(DevolucaoAoCdRepositorio repositorio,
			ConsultaDeLotesParaDevolucao lotes, EventoBarramento barramento) {
		return new DevolucaoAoCdServico(repositorio, lotes, barramento);
	}

	@Bean
	DevolucoesServicoAplicacao devolucoesServicoAplicacao(DevolucaoDeClienteServico devolucaoDeClienteServico,
			DevolucaoAoCdServico devolucaoAoCdServico, DevolucoesRepositorioAplicacao repositorio,
			ConsultaDeLotesParaDevolucao lotes) {
		return new DevolucoesServicoAplicacao(devolucaoDeClienteServico, devolucaoAoCdServico, repositorio, lotes,
				Clock.systemDefaultZone());
	}
}
