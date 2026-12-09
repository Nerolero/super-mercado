package br.edu.cesar.supermercado.apresentacao.devolucoes;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucaoAoCdResumo;
import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucoesServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucoesServicoAplicacao.ItemSolicitado;
import br.edu.cesar.supermercado.aplicacao.devolucoes.LoteEmQuarentenaResumo;

/** Gerenciar Devoluções ao CD (B2B). */
@RestController
@RequestMapping("backend/devolucao-ao-cd")
class DevolucaoAoCdControlador {
	record DevolucaoFormulario(String motivo, List<ItemSolicitado> itens) {
	}

	record Id(String id) {
	}

	@Autowired
	DevolucoesServicoAplicacao servico;

	@GetMapping("pesquisa")
	List<DevolucaoAoCdResumo> pesquisar() {
		return servico.pesquisarDevolucoesAoCd();
	}

	@GetMapping("lotes-em-quarentena")
	List<LoteEmQuarentenaResumo> pesquisarLotesEmQuarentena() {
		return servico.pesquisarLotesEmQuarentena();
	}

	@PostMapping("criacao")
	Id abrir(@RequestBody DevolucaoFormulario formulario) {
		return new Id(servico.abrirDevolucaoAoCd(formulario.motivo(), formulario.itens()));
	}

	@PostMapping("{id}/envio")
	void enviar(@PathVariable("id") String id) {
		servico.enviarAoCd(id);
	}

	@PostMapping("{id}/conclusao")
	void concluir(@PathVariable("id") String id) {
		servico.concluirDevolucaoAoCd(id);
	}
}
