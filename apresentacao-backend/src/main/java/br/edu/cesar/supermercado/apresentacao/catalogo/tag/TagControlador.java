package br.edu.cesar.supermercado.apresentacao.catalogo.tag;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.catalogo.tag.TagResumo;
import br.edu.cesar.supermercado.aplicacao.catalogo.tag.TagServicoAplicacao;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;

/** Gerenciar Tags (William). Leituras são GET; escritas são POST com verbo no caminho. */
@RestController
@RequestMapping("backend/tag")
class TagControlador {
	private @Autowired TagServicoAplicacao tagServicoAplicacao;

	public static class TagDto {
		public String nome;
		public String descricao;
	}

	@RequestMapping(method = GET, path = "pesquisa")
	List<TagResumo> pesquisar() {
		return tagServicoAplicacao.pesquisarResumos();
	}

	@RequestMapping(method = GET, path = "{id}/edicao")
	TagResumo edicao(@PathVariable String id) {
		return tagServicoAplicacao.obterResumo(id).orElseThrow(() -> new IllegalStateException("Tag não encontrada"));
	}

	@RequestMapping(method = POST, path = "criacao")
	String criar(@RequestBody TagDto dto) {
		return tagServicoAplicacao.criar(dto.nome, dto.descricao).getValor();
	}

	@RequestMapping(method = POST, path = "{id}/salvar")
	void salvar(@PathVariable String id, @RequestBody TagDto dto) {
		tagServicoAplicacao.editar(new TagId(id), dto.descricao);
	}

	@RequestMapping(method = POST, path = "{id}/apagar")
	void apagar(@PathVariable String id) {
		tagServicoAplicacao.apagar(new TagId(id));
	}
}
