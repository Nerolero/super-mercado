package br.edu.cesar.supermercado.apresentacao.catalogo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.catalogo.categoria.CategoriaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.categoria.CategoriaServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuParaVendaAdaptador;
import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.tag.TagRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.tag.TagServicoAplicacao;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuServico;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagServico;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeSkuParaVenda;

/** Monta o Catálogo (Luís; Tags: William): SKUs, tags, a lista fixa de categorias e a porta do PDV. Sem relógio: não há regra de data. */
@Configuration
class CatalogoConfiguracao {
	@Bean
	SkuServico skuServico(SkuRepositorio repositorio, CategoriaRepositorio categoriaRepositorio) {
		return new SkuServico(repositorio, categoriaRepositorio);
	}

	@Bean
	SkuServicoAplicacao skuServicoAplicacao(SkuServico skuServico, SkuRepositorioAplicacao repositorio) {
		return new SkuServicoAplicacao(skuServico, repositorio);
	}

	// Porta do PDV (Tomás) implementada sobre o Sku (D81)
	@Bean
	ConsultaDeSkuParaVenda consultaDeSkuParaVenda(SkuRepositorio repositorio) {
		return new SkuParaVendaAdaptador(repositorio);
	}

	@Bean
	CategoriaServicoAplicacao categoriaServicoAplicacao(CategoriaRepositorioAplicacao repositorio) {
		return new CategoriaServicoAplicacao(repositorio);
	}

	// Gerenciar Tags (William)
	@Bean
	TagServico tagServico(TagRepositorio repositorio) {
		return new TagServico(repositorio);
	}

	@Bean
	TagServicoAplicacao tagServicoAplicacao(TagServico tagServico, TagRepositorioAplicacao repositorio) {
		return new TagServicoAplicacao(tagServico, repositorio);
	}
}
