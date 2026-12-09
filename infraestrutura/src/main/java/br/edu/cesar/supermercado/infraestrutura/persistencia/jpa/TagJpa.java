package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.catalogo.tag.TagRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.tag.TagResumo;
import br.edu.cesar.supermercado.dominio.catalogo.tag.Tag;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagRepositorio;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TAG")
class TagJpa {
	// D78: o id é o nome da tag (o mesmo valor de SKU_TAG.TAG_ID)
	@Id
	String id;
	String descricao;
	boolean base;
}

interface TagJpaRepository extends JpaRepository<TagJpa, String> {
	@Query("""
			SELECT t.id AS id, t.descricao AS descricao, t.base AS base,
			       (SELECT COUNT(s) FROM SkuJpa s JOIN s.tags g WHERE g = t.id) AS produtos
			  FROM TagJpa t
			 ORDER BY t.base DESC, t.id""")
	List<TagResumo> pesquisarResumos();

	@Query("""
			SELECT t.id AS id, t.descricao AS descricao, t.base AS base,
			       (SELECT COUNT(s) FROM SkuJpa s JOIN s.tags g WHERE g = t.id) AS produtos
			  FROM TagJpa t
			 WHERE t.id = :id""")
	Optional<TagResumo> obterResumo(String id);

	@Query("SELECT COUNT(s) FROM SkuJpa s JOIN s.tags g WHERE g = :id")
	long contarSkusComTag(String id);
}

/** Mapeamento feito aqui mesmo (a Tag é simples), sem mexer no JpaMapeador. */
@Repository
class TagRepositorioImpl implements TagRepositorio, TagRepositorioAplicacao {
	@Autowired
	TagJpaRepository repositorio;

	@Override
	public void salvar(Tag tag) {
		var jpa = new TagJpa();
		jpa.id = tag.getId().getValor();
		jpa.descricao = tag.getDescricao();
		jpa.base = tag.isBase();
		repositorio.save(jpa);
	}

	@Override
	public Optional<Tag> obter(TagId id) {
		return repositorio.findById(id.getValor()).map(jpa -> new Tag(new TagId(jpa.id), jpa.descricao, jpa.base));
	}

	@Override
	public void apagar(TagId id) {
		repositorio.deleteById(id.getValor());
	}

	@Override
	public boolean emUsoPorSku(TagId id) {
		return repositorio.contarSkusComTag(id.getValor()) > 0;
	}

	@Override
	public List<TagResumo> pesquisarResumos() {
		return repositorio.pesquisarResumos();
	}

	@Override
	public Optional<TagResumo> obterResumo(String id) {
		return repositorio.obterResumo(id);
	}
}
