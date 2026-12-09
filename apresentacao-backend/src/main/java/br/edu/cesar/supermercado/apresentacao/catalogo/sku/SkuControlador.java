package br.edu.cesar.supermercado.apresentacao.catalogo.sku;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.catalogo.categoria.CategoriaServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuResumo;
import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuServicoAplicacao;
import br.edu.cesar.supermercado.apresentacao.BackendMapeador;
import br.edu.cesar.supermercado.apresentacao.catalogo.sku.SkuFormulario.SkuDto;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Cest;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Ncm;
import br.edu.cesar.supermercado.dominio.catalogo.sku.UnidadeDeMedida;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

@RestController
@RequestMapping("backend/sku")
class SkuControlador {
	private @Autowired SkuServicoAplicacao skuServicoAplicacao;
	private @Autowired CategoriaServicoAplicacao categoriaServicoAplicacao;
	private @Autowired BackendMapeador mapeador;

	@RequestMapping(method = GET, path = "pesquisa")
	List<SkuResumo> pesquisar(@RequestParam(required = false) String texto,
			@RequestParam(required = false) String categoria, @RequestParam(required = false) String situacao) {
		return skuServicoAplicacao.pesquisarResumos(texto, categoria, situacao);
	}

	@RequestMapping(method = GET, path = "criacao")
	SkuFormulario criacao() {
		return formulario(new SkuDto());
	}

	@RequestMapping(method = POST, path = "cadastrar")
	String cadastrar(@RequestBody SkuDto dto) {
		return skuServicoAplicacao.cadastrar(mapeador.map(dto.gtin, Gtin.class), dto.descricao,
				mapeador.map(dto.ncm, Ncm.class), mapeador.map(dto.cest, Cest.class), dto.unidadeDeMedida,
				mapeador.map(dto.categoria, CategoriaId.class), tags(dto), dto.precoDeVenda).getValor();
	}

	@RequestMapping(method = GET, path = "{id}/edicao")
	SkuFormulario edicao(@PathVariable String id) {
		var resumo = skuServicoAplicacao.obterResumo(id)
				.orElseThrow(() -> new IllegalStateException("SKU não encontrado"));
		var dto = new SkuDto();
		dto.gtin = resumo.getId();
		dto.descricao = resumo.getDescricao();
		dto.ncm = resumo.getNcm();
		dto.cest = resumo.getCest();
		dto.unidadeDeMedida = UnidadeDeMedida.valueOf(resumo.getUnidadeDeMedida());
		dto.categoria = resumo.getCategoria();
		dto.tags = skuServicoAplicacao.pesquisarTags(id);
		dto.precoDeVenda = resumo.getPrecoDeVenda();
		dto.situacao = resumo.getSituacao();
		return formulario(dto);
	}

	@RequestMapping(method = POST, path = "{id}/salvar")
	void salvar(@PathVariable String id, @RequestBody SkuDto dto) {
		skuServicoAplicacao.editar(mapeador.map(id, SkuId.class), dto.descricao, mapeador.map(dto.ncm, Ncm.class),
				mapeador.map(dto.cest, Cest.class), dto.unidadeDeMedida, mapeador.map(dto.categoria, CategoriaId.class),
				tags(dto), dto.precoDeVenda);
	}

	@RequestMapping(method = POST, path = "{id}/inativar")
	void inativar(@PathVariable String id) {
		skuServicoAplicacao.inativar(mapeador.map(id, SkuId.class));
	}

	@RequestMapping(method = POST, path = "{id}/reativar")
	void reativar(@PathVariable String id) {
		skuServicoAplicacao.reativar(mapeador.map(id, SkuId.class));
	}

	private SkuFormulario formulario(SkuDto dto) {
		return new SkuFormulario(dto, categoriaServicoAplicacao.pesquisarResumos(), List.of(UnidadeDeMedida.values()));
	}

	private List<TagId> tags(SkuDto dto) {
		return dto.tags == null ? List.of() : dto.tags.stream().map(tag -> mapeador.map(tag, TagId.class)).toList();
	}
}
