package br.edu.cesar.supermercado.apresentacao.catalogo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.catalogo.categoria.CategoriaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.categoria.CategoriaServicoAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuServicoAplicacao;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuServico;

/** Monta o Catálogo (Luís): SKUs e a lista fixa de categorias. Sem relógio: não há regra de data. */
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

	@Bean
	CategoriaServicoAplicacao categoriaServicoAplicacao(CategoriaRepositorioAplicacao repositorio) {
		return new CategoriaServicoAplicacao(repositorio);
	}
}
