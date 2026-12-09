package br.edu.cesar.supermercado.aplicacao.catalogo.categoria;

import static org.apache.commons.lang3.Validate.notNull;

import java.util.List;

/** Categorias são uma lista fixa (D79): só consulta, para os formulários de SKU. */
public class CategoriaServicoAplicacao {
	private final CategoriaRepositorioAplicacao repositorio;

	public CategoriaServicoAplicacao(CategoriaRepositorioAplicacao repositorio) {
		notNull(repositorio, "O repositório não pode ser nulo");
		this.repositorio = repositorio;
	}

	public List<CategoriaResumo> pesquisarResumos() {
		return repositorio.pesquisarResumos();
	}
}
