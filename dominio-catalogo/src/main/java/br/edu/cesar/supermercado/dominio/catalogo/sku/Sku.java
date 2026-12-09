package br.edu.cesar.supermercado.dominio.catalogo.sku;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Item mais granular do catálogo (raiz do agregado Skus). O id é o GTIN (D75). */
public class Sku {
	private final Gtin gtin;
	private String descricao;
	private Ncm ncm;
	private Cest cest;
	private UnidadeDeMedida unidadeDeMedida;
	private CategoriaId categoria;
	private List<TagId> tags;
	private BigDecimal precoDeVenda;
	private SituacaoSku situacao;

	public Sku(Gtin gtin, String descricao, Ncm ncm, Cest cest, UnidadeDeMedida unidadeDeMedida,
			CategoriaId categoria, List<TagId> tags, BigDecimal precoDeVenda, SituacaoSku situacao) {
		notNull(gtin, "O GTIN do SKU não pode ser nulo");
		notNull(situacao, "A situação do SKU não pode ser nula");
		this.gtin = gtin;
		this.situacao = situacao;
		alterarDados(descricao, ncm, cest, unidadeDeMedida, categoria, tags, precoDeVenda);
	}

	public void editar(String descricao, Ncm ncm, Cest cest, UnidadeDeMedida unidadeDeMedida, CategoriaId categoria,
			List<TagId> tags, BigDecimal precoDeVenda) {
		// INV-SKU-7
		if (situacao == SituacaoSku.INATIVO) {
			throw new IllegalStateException("SKU inativo não pode ser editado");
		}
		alterarDados(descricao, ncm, cest, unidadeDeMedida, categoria, tags, precoDeVenda);
	}

	/** INV-SKU-1: o SKU não é excluído, é inativado. */
	public void inativar() {
		if (situacao == SituacaoSku.INATIVO) {
			throw new IllegalStateException("O SKU já está inativo");
		}
		situacao = SituacaoSku.INATIVO;
	}

	public void reativar() {
		if (situacao == SituacaoSku.ATIVO) {
			throw new IllegalStateException("O SKU já está ativo");
		}
		situacao = SituacaoSku.ATIVO;
	}

	private void alterarDados(String descricao, Ncm ncm, Cest cest, UnidadeDeMedida unidadeDeMedida,
			CategoriaId categoria, List<TagId> tags, BigDecimal precoDeVenda) {
		// INV-SKU-4/5/8 (o CEST é opcional: null quando não há)
		notBlank(descricao, "A descrição do SKU não pode ser vazia");
		notNull(ncm, "O NCM do SKU não pode ser nulo");
		notNull(unidadeDeMedida, "A unidade de medida do SKU não pode ser nula");
		notNull(categoria, "A categoria do SKU não pode ser nula");
		notNull(tags, "As tags do SKU não podem ser nulas");
		notNull(precoDeVenda, "O preço de venda não pode ser nulo");
		isTrue(precoDeVenda.signum() > 0, "O preço de venda deve ser maior que zero");
		this.descricao = descricao;
		this.ncm = ncm;
		this.cest = cest;
		this.unidadeDeMedida = unidadeDeMedida;
		this.categoria = categoria;
		this.tags = new ArrayList<>(tags);
		this.precoDeVenda = precoDeVenda;
	}

	public SkuId getId() {
		return new SkuId(gtin.getNumero());
	}

	public Gtin getGtin() {
		return gtin;
	}

	public String getDescricao() {
		return descricao;
	}

	public Ncm getNcm() {
		return ncm;
	}

	/** Opcional: null quando o SKU não tem CEST. */
	public Cest getCest() {
		return cest;
	}

	public UnidadeDeMedida getUnidadeDeMedida() {
		return unidadeDeMedida;
	}

	public CategoriaId getCategoria() {
		return categoria;
	}

	public List<TagId> getTags() {
		return List.copyOf(tags);
	}

	public BigDecimal getPrecoDeVenda() {
		return precoDeVenda;
	}

	public SituacaoSku getSituacao() {
		return situacao;
	}
}
