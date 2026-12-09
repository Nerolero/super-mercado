package br.edu.cesar.supermercado.apresentacao.comercial;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.comercial.PrecoResumo;
import br.edu.cesar.supermercado.aplicacao.comercial.PromocaoResumo;
import br.edu.cesar.supermercado.aplicacao.comercial.PromocaoServicoAplicacao;
import br.edu.cesar.supermercado.dominio.comercial.promocao.AlvoPromocao;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoId;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Gerenciar Promoções (William). Leituras são GET; escritas são POST com verbo no caminho. */
@RestController
@RequestMapping("backend/promocao")
class PromocaoControlador {
	private @Autowired PromocaoServicoAplicacao servico;

	public static class PromocaoDto {
		public String nome;
		public AlvoPromocao alvo;
		public String sku;
		public String lote;
		public BigDecimal percentual;
		public LocalDate inicio;
		public LocalDate fim;
	}

	/** Dados de apoio do formulário: teto da cooperativa, alvos e o dia de hoje (relógio do servidor). */
	public record PromocaoFormulario(BigDecimal teto, List<AlvoPromocao> alvos, LocalDate hoje) {
	}

	@RequestMapping(method = GET, path = "pesquisa")
	List<PromocaoResumo> pesquisar(@RequestParam(required = false) String situacao) {
		return servico.pesquisarResumos(situacao);
	}

	@RequestMapping(method = GET, path = "formulario")
	PromocaoFormulario formulario() {
		return new PromocaoFormulario(servico.tetoDeDesconto(), List.of(AlvoPromocao.values()), servico.hoje());
	}

	@RequestMapping(method = GET, path = "{id}/edicao")
	PromocaoResumo edicao(@PathVariable String id) {
		return servico.obterResumo(id).orElseThrow(() -> new IllegalStateException("Promoção não encontrada"));
	}

	@RequestMapping(method = POST, path = "criacao")
	String criar(@RequestBody PromocaoDto dto) {
		return servico.criar(dto.nome, dto.alvo, sku(dto.sku), lote(dto.lote), dto.percentual, dto.inicio, dto.fim)
				.getValor();
	}

	@RequestMapping(method = POST, path = "{id}/salvar")
	void salvar(@PathVariable String id, @RequestBody PromocaoDto dto) {
		servico.editar(new PromocaoId(id), dto.nome, dto.percentual, dto.inicio, dto.fim);
	}

	@RequestMapping(method = POST, path = "{id}/encerrar")
	void encerrar(@PathVariable String id) {
		servico.encerrar(new PromocaoId(id));
	}

	/** Preço final (Decorator) do SKU vendido do lote no dia; sem dia = hoje. */
	@RequestMapping(method = GET, path = "preco-final")
	PrecoResumo precoFinal(@RequestParam String sku, @RequestParam(required = false) String lote,
			@RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate dia) {
		return servico.precoFinal(new SkuId(sku), lote(lote), dia);
	}

	private static SkuId sku(String valor) {
		return valor == null || valor.isBlank() ? null : new SkuId(valor);
	}

	private static LoteId lote(String valor) {
		return valor == null || valor.isBlank() ? null : new LoteId(valor);
	}
}
