package br.edu.cesar.supermercado.apresentacao.auditoria;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.auditoria.AuditoriaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.auditoria.AuditoriaServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.auditoria.ExecucaoDeRegraResumo;

/** Auditoria do EDR: só leitura das execuções de regra gravadas pelo Motor EDR (William). */
@RestController
@RequestMapping("backend/auditoria")
class AuditoriaControlador {
	@Configuration
	static class AuditoriaConfiguracao {
		@Bean
		AuditoriaServicoAplicacao auditoriaServicoAplicacao(AuditoriaRepositorioAplicacao repositorio) {
			return new AuditoriaServicoAplicacao(repositorio);
		}
	}

	@Autowired
	AuditoriaServicoAplicacao servico;

	@GetMapping("pesquisa")
	List<ExecucaoDeRegraResumo> pesquisar(@RequestParam("inicio") @DateTimeFormat(iso = ISO.DATE) LocalDate inicio,
			@RequestParam("fim") @DateTimeFormat(iso = ISO.DATE) LocalDate fim) {
		return servico.pesquisar(inicio, fim);
	}
}
