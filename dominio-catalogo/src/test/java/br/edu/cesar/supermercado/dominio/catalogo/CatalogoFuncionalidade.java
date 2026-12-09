package br.edu.cesar.supermercado.dominio.catalogo;

import br.edu.cesar.supermercado.dominio.catalogo.infraestrutura.persistencia.memoria.Repositorio;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuServico;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagServico;

/** Base dos passos BDD do Catálogo: repositório em memória e serviços (sem relógio: não há regra de data). */
public class CatalogoFuncionalidade {
	protected final Repositorio repositorio = new Repositorio();
	protected final SkuServico skuServico = new SkuServico(repositorio, repositorio);
	protected final TagServico tagServico = new TagServico(repositorio);
}
