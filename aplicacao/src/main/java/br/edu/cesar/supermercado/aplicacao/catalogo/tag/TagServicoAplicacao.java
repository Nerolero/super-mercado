package br.edu.cesar.supermercado.aplicacao.catalogo.tag;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagServico;

public class TagServicoAplicacao {
	private final TagServico tagServico;
	private final TagRepositorioAplicacao repositorio;

	public TagServicoAplicacao(TagServico tagServico, TagRepositorioAplicacao repositorio) {
		notNull(tagServico, "O serviço de tags não pode ser nulo");
		notNull(repositorio, "O repositório não pode ser nulo");
		this.tagServico = tagServico;
		this.repositorio = repositorio;
	}

	@Transactional
	public TagId criar(String nome, String descricao) {
		return tagServico.criar(nome, descricao);
	}

	@Transactional
	public void editar(TagId id, String descricao) {
		tagServico.editar(id, descricao);
	}

	@Transactional
	public void apagar(TagId id) {
		tagServico.apagar(id);
	}

	public List<TagResumo> pesquisarResumos() {
		return repositorio.pesquisarResumos();
	}

	public Optional<TagResumo> obterResumo(String id) {
		notBlank(id, "O nome da tag não pode ser vazio");
		return repositorio.obterResumo(id);
	}
}
