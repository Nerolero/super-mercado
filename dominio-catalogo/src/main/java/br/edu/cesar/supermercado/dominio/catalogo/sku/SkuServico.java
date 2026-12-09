package br.edu.cesar.supermercado.dominio.catalogo.sku;

import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.util.List;

import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Gerenciar Produtos: cadastro, edição, inativação e reativação do SKU. */
public class SkuServico {
	private final SkuRepositorio repositorio;
	private final CategoriaRepositorio categoriaRepositorio;

	public SkuServico(SkuRepositorio repositorio, CategoriaRepositorio categoriaRepositorio) {
		notNull(repositorio, "O repositório de SKUs não pode ser nulo");
		notNull(categoriaRepositorio, "O repositório de categorias não pode ser nulo");
		this.repositorio = repositorio;
		this.categoriaRepositorio = categoriaRepositorio;
	}

	public SkuId cadastrar(Gtin gtin, String descricao, Ncm ncm, Cest cest, UnidadeDeMedida unidadeDeMedida,
			CategoriaId categoria, List<TagId> tags, BigDecimal precoDeVenda) {
		notNull(gtin, "O GTIN do SKU não pode ser nulo");
		// INV-SKU-3: o GTIN é o id do SKU
		if (repositorio.obter(new SkuId(gtin.getNumero())).isPresent()) {
			throw new IllegalStateException("Já existe um SKU com este GTIN");
		}
		verificarCategoria(categoria);
		var sku = new Sku(gtin, descricao, ncm, cest, unidadeDeMedida, categoria, tags, precoDeVenda, SituacaoSku.ATIVO);
		repositorio.salvar(sku);
		return sku.getId();
	}

	public void editar(SkuId id, String descricao, Ncm ncm, Cest cest, UnidadeDeMedida unidadeDeMedida,
			CategoriaId categoria, List<TagId> tags, BigDecimal precoDeVenda) {
		var sku = obter(id);
		verificarCategoria(categoria);
		sku.editar(descricao, ncm, cest, unidadeDeMedida, categoria, tags, precoDeVenda);
		repositorio.salvar(sku);
	}

	public void inativar(SkuId id) {
		var sku = obter(id);
		sku.inativar();
		repositorio.salvar(sku);
	}

	public void reativar(SkuId id) {
		var sku = obter(id);
		sku.reativar();
		repositorio.salvar(sku);
	}

	// INV-SKU-6: só categorias da lista fixa
	private void verificarCategoria(CategoriaId categoria) {
		notNull(categoria, "A categoria do SKU não pode ser nula");
		if (categoriaRepositorio.obter(categoria).isEmpty()) {
			throw new IllegalStateException("Categoria não encontrada");
		}
	}

	private Sku obter(SkuId id) {
		notNull(id, "O id do SKU não pode ser nulo");
		return repositorio.obter(id).orElseThrow(() -> new IllegalStateException("SKU não encontrado"));
	}
}
