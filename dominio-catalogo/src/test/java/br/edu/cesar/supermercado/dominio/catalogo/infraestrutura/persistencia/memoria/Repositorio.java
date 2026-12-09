package br.edu.cesar.supermercado.dominio.catalogo.infraestrutura.persistencia.memoria;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.catalogo.categoria.Categoria;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Sku;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.tag.Tag;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Repositório em memória dos testes BDD do contexto Catálogo. */
public class Repositorio implements SkuRepositorio, CategoriaRepositorio, TagRepositorio {
	private final Map<SkuId, Sku> skus = new LinkedHashMap<>();
	private final Map<CategoriaId, Categoria> categorias = new LinkedHashMap<>();
	private final Map<TagId, Tag> tags = new LinkedHashMap<>();

	@Override
	public void salvar(Sku sku) {
		skus.put(sku.getId(), sku);
	}

	@Override
	public Optional<Sku> obter(SkuId id) {
		return Optional.ofNullable(skus.get(id));
	}

	/** A lista de categorias é fixa (migração SQL); nos testes ela é montada pelo Contexto. */
	public void salvar(Categoria categoria) {
		categorias.put(categoria.getId(), categoria);
	}

	@Override
	public Optional<Categoria> obter(CategoriaId id) {
		return Optional.ofNullable(categorias.get(id));
	}

	@Override
	public List<Categoria> listar() {
		return new ArrayList<>(categorias.values());
	}

	@Override
	public void salvar(Tag tag) {
		tags.put(tag.getId(), tag);
	}

	@Override
	public Optional<Tag> obter(TagId id) {
		return Optional.ofNullable(tags.get(id));
	}

	@Override
	public void apagar(TagId id) {
		tags.remove(id);
	}

	@Override
	public boolean emUsoPorSku(TagId id) {
		return skus.values().stream().anyMatch(sku -> sku.getTags().contains(id));
	}
}
