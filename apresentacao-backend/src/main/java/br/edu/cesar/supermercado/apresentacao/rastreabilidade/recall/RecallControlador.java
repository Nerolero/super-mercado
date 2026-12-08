package br.edu.cesar.supermercado.apresentacao.rastreabilidade.recall;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.LoteDoSkuResumo;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallResumo;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallServicoAplicacao;

/** Gerenciar Recall. */
@RestController
@RequestMapping("backend/recall")
class RecallControlador {
	record RecallFormulario(String numero, String origem, String sku, String motivo, List<String> lotes) {
	}

	record RecolhimentoFormulario(String lote, Integer quantidade) {
	}

	record DestinoFormulario(String destino) {
	}

	@Autowired
	RecallServicoAplicacao servico;

	@GetMapping("pesquisa")
	List<RecallResumo> pesquisar() {
		return servico.pesquisar();
	}

	@GetMapping("lotes-do-sku")
	List<LoteDoSkuResumo> pesquisarLotesDoSku(@RequestParam("sku") String sku) {
		return servico.pesquisarLotesDoSku(sku);
	}

	@PostMapping("criacao")
	void registrar(@RequestBody RecallFormulario formulario) {
		servico.registrar(formulario.numero(), formulario.origem(), formulario.sku(), formulario.motivo(),
				formulario.lotes());
	}

	@PostMapping("{id}/recolhimento")
	void registrarRecolhimento(@PathVariable("id") String id, @RequestBody RecolhimentoFormulario formulario) {
		var quantidade = formulario.quantidade() == null ? 0 : formulario.quantidade();
		servico.registrarRecolhimento(id, formulario.lote(), quantidade);
	}

	@PostMapping("{id}/destino")
	void definirDestino(@PathVariable("id") String id, @RequestBody DestinoFormulario formulario) {
		servico.definirDestino(id, formulario.destino());
	}

	@PostMapping("{id}/encerramento")
	void encerrar(@PathVariable("id") String id) {
		servico.encerrar(id);
	}
}
