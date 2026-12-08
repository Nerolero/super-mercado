package br.edu.cesar.supermercado.apresentacao.vendas;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.vendas.VendaResumo;
import br.edu.cesar.supermercado.aplicacao.vendas.VendaServicoAplicacao;

/** PDV Frente de Caixa. Leituras são GET; escritas são POST com caminho de verbo. */
@RestController
@RequestMapping("backend/venda")
class VendaControlador {
	record AberturaFormulario(String operador) {
	}

	record ItemFormulario(String gtin, Integer quantidade) {
	}

	record FechamentoFormulario(String formaPagamento) {
	}

	record Preco(String gtin, BigDecimal preco) {
	}

	@Autowired
	VendaServicoAplicacao servico;

	@PostMapping("abertura")
	VendaResumo abrir(@RequestBody AberturaFormulario formulario) {
		return servico.obter(servico.abrir(formulario.operador()));
	}

	@GetMapping("{id}")
	VendaResumo obter(@PathVariable("id") String id) {
		return servico.obter(id);
	}

	@PostMapping("{id}/item")
	VendaResumo adicionarItem(@PathVariable("id") String id, @RequestBody ItemFormulario formulario) {
		var quantidade = formulario.quantidade() == null ? 1 : formulario.quantidade();
		servico.adicionarItem(id, formulario.gtin(), quantidade);
		return servico.obter(id);
	}

	@PostMapping("{id}/item/{indice}/cancelamento")
	VendaResumo cancelarItem(@PathVariable("id") String id, @PathVariable("indice") int indice) {
		servico.cancelarItem(id, indice);
		return servico.obter(id);
	}

	@PostMapping("{id}/fechamento")
	VendaResumo fechar(@PathVariable("id") String id, @RequestBody FechamentoFormulario formulario) {
		servico.fechar(id, formulario.formaPagamento());
		return servico.obter(id);
	}

	@PostMapping("{id}/cancelamento")
	VendaResumo cancelar(@PathVariable("id") String id) {
		servico.cancelar(id);
		return servico.obter(id);
	}

	@GetMapping("preco")
	Preco consultarPreco(@RequestParam("gtin") String gtin) {
		return new Preco(gtin, servico.consultarPreco(gtin));
	}

	@GetMapping("pesquisa")
	List<VendaResumo> pesquisar(@RequestParam("inicio") @DateTimeFormat(iso = ISO.DATE) LocalDate inicio,
			@RequestParam("fim") @DateTimeFormat(iso = ISO.DATE) LocalDate fim) {
		return servico.pesquisar(inicio, fim);
	}
}
