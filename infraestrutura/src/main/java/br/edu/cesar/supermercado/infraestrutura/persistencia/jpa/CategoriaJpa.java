package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.catalogo.categoria.CategoriaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.categoria.CategoriaResumo;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.Categoria;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaRepositorio;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CATEGORIA")
class CategoriaJpa {
	@Id
	String id;
	String nome;
}

interface CategoriaJpaRepository extends JpaRepository<CategoriaJpa, String> {
	@Query("SELECT c.id AS id, c.nome AS nome FROM CategoriaJpa c ORDER BY c.nome")
	List<CategoriaResumo> pesquisarResumos();
}

@Repository
class CategoriaRepositorioImpl implements CategoriaRepositorio, CategoriaRepositorioAplicacao {
	@Autowired
	CategoriaJpaRepository repositorio;

	@Autowired
	JpaMapeador mapeador;

	@Override
	public Optional<Categoria> obter(CategoriaId id) {
		return repositorio.findById(id.getValor()).map(jpa -> mapeador.map(jpa, Categoria.class));
	}

	@Override
	public List<Categoria> listar() {
		return repositorio.findAll().stream().map(jpa -> mapeador.map(jpa, Categoria.class)).toList();
	}

	@Override
	public List<CategoriaResumo> pesquisarResumos() {
		return repositorio.pesquisarResumos();
	}
}
