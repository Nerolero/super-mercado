package br.edu.cesar.supermercado.apresentacao.devolucoes;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucaoDeClienteResumo;
import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucoesServicoAplicacao;

/** Gerenciar Devoluções de Cliente (B2C). */
@RestController
@RequestMapping("backend/devolucao-de-cliente")
class DevolucaoDeClienteControlador {
	record DevolucaoFormulario(String venda, String lote, Integer quantidade, String motivo) {
	}

	record DestinacaoFormulario(String destinacao) {
	}

	record Id(String id) {
	}

	@Autowired
	DevolucoesServicoAplicacao servico;

	@GetMapping("pesquisa")
	List<DevolucaoDeClienteResumo> pesquisar() {
		return servico.pesquisarDevolucoesDeCliente();
	}

	@PostMapping("criacao")
	Id registrar(@RequestBody DevolucaoFormulario formulario) {
		var quantidade = formulario.quantidade() == null ? 0 : formulario.quantidade();
		return new Id(servico.registrarDevolucaoDeCliente(formulario.venda(), formulario.lote(), quantidade,
				formulario.motivo()));
	}

	@PostMapping("{id}/destinacao")
	void definirDestinacao(@PathVariable("id") String id, @RequestBody DestinacaoFormulario formulario) {
		servico.definirDestinacao(id, formulario.destinacao());
	}
}
