package br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteResumo;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.MovimentacaoDeLoteResumo;
import br.edu.cesar.supermercado.apresentacao.BackendMapeador;
import br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote.LoteFormulario.AjusteDeInventarioDto;
import br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote.LoteFormulario.BaixaPorPerdaDto;
import br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote.LoteFormulario.BaixaPorPerdaFormulario;
import br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote.LoteFormulario.LoteDto;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.MotivoPerda;

@RestController
@RequestMapping("backend/lote")
class LoteControlador {
	private @Autowired LoteServicoAplicacao loteServicoAplicacao;
	private @Autowired BackendMapeador mapeador;

	@RequestMapping(method = GET, path = "pesquisa")
	List<LoteResumo> pesquisar(@RequestParam String sku) {
		return loteServicoAplicacao.pesquisarResumos(sku);
	}

	@RequestMapping(method = GET, path = "ordem-de-saida")
	List<LoteResumo> ordemDeSaida(@RequestParam String sku) {
		return loteServicoAplicacao.pesquisarOrdemDeSaida(mapeador.map(sku, SkuId.class));
	}

	@RequestMapping(method = GET, path = "criacao")
	LoteFormulario criacao() {
		return new LoteFormulario(new LoteDto());
	}

	@RequestMapping(method = POST, path = "registrar")
	String registrar(@RequestBody LoteDto dto) {
		return loteServicoAplicacao
				.registrar(mapeador.map(dto.sku, SkuId.class), dto.numero, dto.validade, dto.quantidade).getValor();
	}

	@RequestMapping(method = GET, path = "{id}/movimentacoes")
	List<MovimentacaoDeLoteResumo> movimentacoes(@PathVariable String id) {
		return loteServicoAplicacao.pesquisarMovimentacoes(id);
	}

	@RequestMapping(method = POST, path = "{id}/ajustar-quantidade")
	void ajustarQuantidade(@PathVariable String id, @RequestBody AjusteDeInventarioDto dto) {
		loteServicoAplicacao.ajustarQuantidade(mapeador.map(id, LoteId.class), dto.quantidade);
	}

	@RequestMapping(method = GET, path = "baixa-por-perda")
	BaixaPorPerdaFormulario baixaPorPerda() {
		return new BaixaPorPerdaFormulario(new BaixaPorPerdaDto(), List.of(MotivoPerda.values()));
	}

	@RequestMapping(method = POST, path = "{id}/baixar-por-perda")
	void baixarPorPerda(@PathVariable String id, @RequestBody BaixaPorPerdaDto dto) {
		loteServicoAplicacao.baixarPorPerda(mapeador.map(id, LoteId.class), dto.quantidade, dto.motivo);
	}
}
