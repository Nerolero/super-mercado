package br.edu.cesar.supermercado.aplicacao.catalogo.sku;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Cest;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Ncm;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuServico;
import br.edu.cesar.supermercado.dominio.catalogo.sku.UnidadeDeMedida;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

public class SkuServicoAplicacao {
	private final SkuServico skuServico;
	private final SkuRepositorioAplicacao repositorio;

	public SkuServicoAplicacao(SkuServico skuServico, SkuRepositorioAplicacao repositorio) {
		notNull(skuServico, "O serviço de SKUs não pode ser nulo");
		notNull(repositorio, "O repositório não pode ser nulo");
		this.skuServico = skuServico;
		this.repositorio = repositorio;
	}

	@Transactional
	public SkuId cadastrar(Gtin gtin, String descricao, Ncm ncm, Cest cest, UnidadeDeMedida unidadeDeMedida,
			CategoriaId categoria, List<TagId> tags, BigDecimal precoDeVenda) {
		return skuServico.cadastrar(gtin, descricao, ncm, cest, unidadeDeMedida, categoria, tags, precoDeVenda);
	}

	@Transactional
	public void editar(SkuId id, String descricao, Ncm ncm, Cest cest, UnidadeDeMedida unidadeDeMedida,
			CategoriaId categoria, List<TagId> tags, BigDecimal precoDeVenda) {
		skuServico.editar(id, descricao, ncm, cest, unidadeDeMedida, categoria, tags, precoDeVenda);
	}

	@Transactional
	public void inativar(SkuId id) {
		skuServico.inativar(id);
	}

	@Transactional
	public void reativar(SkuId id) {
		skuServico.reativar(id);
	}

	public List<SkuResumo> pesquisarResumos(String texto, String categoria, String situacao) {
		return repositorio.pesquisarResumos(vazioComoNulo(texto), vazioComoNulo(categoria), vazioComoNulo(situacao));
	}

	public Optional<SkuResumo> obterResumo(String id) {
		notBlank(id, "O id do SKU não pode ser vazio");
		return repositorio.obterResumo(id);
	}

	public List<String> pesquisarTags(String id) {
		notBlank(id, "O id do SKU não pode ser vazio");
		return repositorio.pesquisarTags(id);
	}

	private static String vazioComoNulo(String filtro) {
		return filtro == null || filtro.isBlank() ? null : filtro.trim();
	}
}
