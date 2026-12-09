package br.edu.cesar.supermercado.dominio.catalogo.categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepositorio {
	Optional<Categoria> obter(CategoriaId id);

	List<Categoria> listar();
}
