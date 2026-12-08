package br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteResumo;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteServicoAplicacao;
import br.edu.cesar.supermercado.apresentacao.BackendMapeador;
import br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote.LoteFormulario.LoteDto;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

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
}
