package br.edu.cesar.supermercado.apresentacao.relatorios;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucoesRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.relatorios.RelatorioDeDevolucoes;
import br.edu.cesar.supermercado.aplicacao.relatorios.RelatorioDeVendas;
import br.edu.cesar.supermercado.aplicacao.relatorios.RelatorioServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.vendas.VendaRepositorioAplicacao;

/** Consultar Relatórios: só leitura. */
@RestController
@RequestMapping("backend/relatorio")
class RelatorioControlador {
	@Configuration
	static class RelatorioConfiguracao {
		@Bean
		RelatorioServicoAplicacao relatorioServicoAplicacao(VendaRepositorioAplicacao vendas,
				DevolucoesRepositorioAplicacao devolucoes, RecallRepositorioAplicacao recalls) {
			return new RelatorioServicoAplicacao(vendas, devolucoes, recalls);
		}
	}

	@Autowired
	RelatorioServicoAplicacao servico;

	@GetMapping("vendas")
	RelatorioDeVendas vendas(@RequestParam("inicio") @DateTimeFormat(iso = ISO.DATE) LocalDate inicio,
			@RequestParam("fim") @DateTimeFormat(iso = ISO.DATE) LocalDate fim) {
		return servico.vendas(inicio, fim);
	}

	@GetMapping("devolucoes")
	RelatorioDeDevolucoes devolucoes(@RequestParam("inicio") @DateTimeFormat(iso = ISO.DATE) LocalDate inicio,
			@RequestParam("fim") @DateTimeFormat(iso = ISO.DATE) LocalDate fim) {
		return servico.devolucoes(inicio, fim);
	}
}
