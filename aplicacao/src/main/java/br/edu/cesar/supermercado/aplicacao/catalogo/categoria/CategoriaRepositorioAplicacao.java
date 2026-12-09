package br.edu.cesar.supermercado.aplicacao.catalogo.categoria;

import java.util.List;

public interface CategoriaRepositorioAplicacao {
	/** Categorias da lista fixa, por nome. */
	List<CategoriaResumo> pesquisarResumos();
}
