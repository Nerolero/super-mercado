package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.catalogo.sku.SkuResumo;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Sku;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "SKU")
class SkuJpa {
	// D75: o id é o GTIN
	@Id
	String id;
	String descricao;
	@Embedded
	@AttributeOverride(name = "codigo", column = @Column(name = "NCM"))
	NcmJpa ncm;
	// Opcional: sem CEST, a coluna fica nula e o embeddable volta nulo
	@Embedded
	@AttributeOverride(name = "codigo", column = @Column(name = "CEST"))
	CestJpa cest;
	String unidadeDeMedida;
	BigDecimal precoDeVenda;
	@ManyToOne
	@JoinColumn(name = "CATEGORIA_ID")
	CategoriaJpa categoria;
	// D78: só os ids das tags, na ordem informada
	@ElementCollection
	@CollectionTable(name = "SKU_TAG", joinColumns = @JoinColumn(name = "SKU_ID"))
	@OrderColumn(name = "ORDEM")
	@Column(name = "TAG_ID")
	List<String> tags = new ArrayList<>();
	String situacao;
}

@Embeddable
class NcmJpa {
	String codigo;
}

@Embeddable
class CestJpa {
	String codigo;
}

interface SkuJpaRepository extends JpaRepository<SkuJpa, String> {
	@Query("""
			SELECT s.id AS id, s.descricao AS descricao, s.ncm.codigo AS ncm, s.cest.codigo AS cest,
			       s.unidadeDeMedida AS unidadeDeMedida, c.id AS categoria, c.nome AS categoriaNome,
			       s.precoDeVenda AS precoDeVenda, s.situacao AS situacao
			  FROM SkuJpa s JOIN s.categoria c
			 WHERE (:texto IS NULL OR LOWER(s.descricao) LIKE LOWER(CONCAT('%', :texto, '%')) OR s.id LIKE CONCAT(:texto, '%'))
			   AND (:categoria IS NULL OR c.id = :categoria)
			   AND (:situacao IS NULL OR s.situacao = :situacao)
			 ORDER BY s.descricao""")
	List<SkuResumo> pesquisarResumos(String texto, String categoria, String situacao);

	@Query("""
			SELECT s.id AS id, s.descricao AS descricao, s.ncm.codigo AS ncm, s.cest.codigo AS cest,
			       s.unidadeDeMedida AS unidadeDeMedida, c.id AS categoria, c.nome AS categoriaNome,
			       s.precoDeVenda AS precoDeVenda, s.situacao AS situacao
			  FROM SkuJpa s JOIN s.categoria c
			 WHERE s.id = :id""")
	Optional<SkuResumo> obterResumo(String id);

	@Query("SELECT t FROM SkuJpa s JOIN s.tags t WHERE s.id = :id ORDER BY INDEX(t)")
	List<String> pesquisarTags(String id);
}

@Repository
class SkuRepositorioImpl implements SkuRepositorio, SkuRepositorioAplicacao {
	@Autowired
	SkuJpaRepository repositorio;

	@Autowired
	JpaMapeador mapeador;

	@Override
	public void salvar(Sku sku) {
		repositorio.save(mapeador.map(sku, SkuJpa.class));
	}

	// L8: o mapeamento percorre a coleção lazy de tags
	@Override
	@Transactional(readOnly = true)
	public Optional<Sku> obter(SkuId id) {
		return repositorio.findById(id.getValor()).map(jpa -> mapeador.map(jpa, Sku.class));
	}

	@Override
	public List<SkuResumo> pesquisarResumos(String texto, String categoria, String situacao) {
		return repositorio.pesquisarResumos(texto, categoria, situacao);
	}

	@Override
	public Optional<SkuResumo> obterResumo(String id) {
		return repositorio.obterResumo(id);
	}

	@Override
	public List<String> pesquisarTags(String id) {
		return repositorio.pesquisarTags(id);
	}
}
