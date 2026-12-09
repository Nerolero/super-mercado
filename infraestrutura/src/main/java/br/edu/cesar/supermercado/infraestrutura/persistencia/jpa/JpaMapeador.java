package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import java.util.ArrayList;

import org.modelmapper.AbstractConverter;
import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration.AccessLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.dominio.catalogo.categoria.Categoria;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Cest;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Ncm;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SituacaoSku;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Sku;
import br.edu.cesar.supermercado.dominio.catalogo.sku.UnidadeDeMedida;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.AjusteDeInventario;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.BaixaPorDevolucaoAoCd;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.BaixaPorPerda;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.BaixaPorVenda;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Descarte;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.MotivoPerda;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.MovimentacaoDeLote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.RetornoDeCliente;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.SituacaoLote;

/** Converte entre o modelo de domínio e o modelo de persistência (L10). Jpa → domínio passa pelo construtor. */
@Component
class JpaMapeador extends ModelMapper {
	// CategoriaId → CategoriaJpa via findById (a categoria é outro agregado: @ManyToOne)
	@Autowired
	@Lazy
	CategoriaJpaRepository categoriaRepositorio;

	JpaMapeador() {
		getConfiguration().setFieldMatchingEnabled(true).setFieldAccessLevel(AccessLevel.PRIVATE);

		addConverter(new AbstractConverter<LoteJpa, Lote>() {
			@Override
			protected Lote convert(LoteJpa source) {
				var movimentacoes = source.movimentacoes.stream().map(m -> movimentacao(m)).toList();
				var situacao = source.situacao == null ? null : SituacaoLote.valueOf(source.situacao);
				return new Lote(new LoteId(source.id), source.numero, new SkuId(source.sku), source.validade,
						source.quantidade, movimentacoes, situacao);
			}
		});
		addConverter(new AbstractConverter<Lote, LoteJpa>() {
			@Override
			protected LoteJpa convert(Lote source) {
				var jpa = new LoteJpa();
				jpa.id = source.getId().getValor();
				jpa.numero = source.getNumero();
				jpa.sku = source.getSku().getValor();
				jpa.validade = source.getValidade();
				jpa.quantidade = source.getQuantidade();
				jpa.situacao = source.getSituacaoRegistrada() == null ? null : source.getSituacaoRegistrada().name();
				jpa.movimentacoes = new ArrayList<>(source.getMovimentacoes().stream().map(m -> movimentacao(m)).toList());
				return jpa;
			}
		});
		configurarCatalogo();
	}

	private void configurarCatalogo() {
		addConverter(new AbstractConverter<CategoriaJpa, Categoria>() {
			@Override
			protected Categoria convert(CategoriaJpa source) {
				return new Categoria(new CategoriaId(source.id), source.nome);
			}
		});
		addConverter(new AbstractConverter<SkuJpa, Sku>() {
			@Override
			protected Sku convert(SkuJpa source) {
				var cest = source.cest == null || source.cest.codigo == null ? null : new Cest(source.cest.codigo);
				var tags = source.tags.stream().map(TagId::new).toList();
				return new Sku(new Gtin(source.id), source.descricao, new Ncm(source.ncm.codigo), cest,
						UnidadeDeMedida.valueOf(source.unidadeDeMedida), new CategoriaId(source.categoria.id), tags,
						source.precoDeVenda, SituacaoSku.valueOf(source.situacao));
			}
		});
		addConverter(new AbstractConverter<Sku, SkuJpa>() {
			@Override
			protected SkuJpa convert(Sku source) {
				var jpa = new SkuJpa();
				jpa.id = source.getGtin().getNumero();
				jpa.descricao = source.getDescricao();
				jpa.ncm = new NcmJpa();
				jpa.ncm.codigo = source.getNcm().getCodigo();
				if (source.getCest() != null) {
					jpa.cest = new CestJpa();
					jpa.cest.codigo = source.getCest().getCodigo();
				}
				jpa.unidadeDeMedida = source.getUnidadeDeMedida().name();
				jpa.precoDeVenda = source.getPrecoDeVenda();
				jpa.categoria = categoriaRepositorio.findById(source.getCategoria().getValor()).orElse(null);
				jpa.tags = new ArrayList<>(source.getTags().stream().map(TagId::getValor).toList());
				jpa.situacao = source.getSituacao().name();
				return jpa;
			}
		});
	}

	private static MovimentacaoDeLote movimentacao(MovimentacaoDeLoteJpa jpa) {
		return switch (jpa.tipo) {
			case "AJUSTE" -> new AjusteDeInventario(jpa.quantidade);
			case "BAIXA" -> new BaixaPorPerda(jpa.quantidade, MotivoPerda.valueOf(jpa.motivo));
			case "VENDA" -> new BaixaPorVenda(jpa.quantidade);
			case "DEVOLUCAO_AO_CD" -> new BaixaPorDevolucaoAoCd(jpa.quantidade);
			case "RETORNO_DE_CLIENTE" -> new RetornoDeCliente(jpa.quantidade);
			case "DESCARTE" -> new Descarte(jpa.quantidade);
			default -> throw new IllegalStateException("Tipo de movimentação desconhecido: " + jpa.tipo);
		};
	}

	private static MovimentacaoDeLoteJpa movimentacao(MovimentacaoDeLote movimentacao) {
		var jpa = new MovimentacaoDeLoteJpa();
		jpa.quantidade = movimentacao.getQuantidade();
		switch (movimentacao) {
			case AjusteDeInventario a -> jpa.tipo = "AJUSTE";
			case BaixaPorPerda b -> {
				jpa.tipo = "BAIXA";
				jpa.motivo = b.getMotivo().name();
			}
			case BaixaPorVenda v -> jpa.tipo = "VENDA";
			case BaixaPorDevolucaoAoCd d -> jpa.tipo = "DEVOLUCAO_AO_CD";
			case RetornoDeCliente r -> jpa.tipo = "RETORNO_DE_CLIENTE";
			case Descarte d -> jpa.tipo = "DESCARTE";
		}
		return jpa;
	}

	@Override
	public <D> D map(Object source, Class<D> destinationType) {
		return source != null ? super.map(source, destinationType) : null;
	}
}
