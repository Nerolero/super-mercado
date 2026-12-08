package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteResumo;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "LOTE")
class LoteJpa {
	@Id
	String id;
	String numero;
	@Column(name = "SKU_ID")
	String sku;
	LocalDate validade;
	int quantidade;
}

interface LoteJpaRepository extends JpaRepository<LoteJpa, String> {
	boolean existsByNumeroAndSku(String numero, String sku);

	List<LoteJpa> findBySku(String sku);

	// Mesma regra de Lote.situacao (INV-LOTE-9), repetida aqui só para a leitura (D40)
	@Query("""
			SELECT l.id AS id, l.numero AS numero, l.sku AS sku, l.validade AS validade, l.quantidade AS quantidade,
			       CASE WHEN l.quantidade = 0 THEN 'ESGOTADO'
			            WHEN l.validade < :hoje THEN 'VENCIDO'
			            ELSE 'ATIVO' END AS situacao
			  FROM LoteJpa l
			 WHERE l.sku = :sku
			 ORDER BY l.validade, l.numero""")
	List<LoteResumo> pesquisarResumos(String sku, LocalDate hoje);
}

@Repository
class LoteRepositorioImpl implements LoteRepositorio, LoteRepositorioAplicacao {
	@Autowired
	LoteJpaRepository repositorio;

	@Autowired
	JpaMapeador mapeador;

	@Override
	public void salvar(Lote lote) {
		repositorio.save(mapeador.map(lote, LoteJpa.class));
	}

	@Override
	public Optional<Lote> obter(LoteId id) {
		return repositorio.findById(id.getValor()).map(jpa -> mapeador.map(jpa, Lote.class));
	}

	@Override
	public boolean existePorNumero(String numero, SkuId sku) {
		return repositorio.existsByNumeroAndSku(numero, sku.getValor());
	}

	@Override
	public List<Lote> pesquisarPorSku(SkuId sku) {
		return repositorio.findBySku(sku.getValor()).stream().map(jpa -> mapeador.map(jpa, Lote.class)).toList();
	}

	@Override
	public List<LoteResumo> pesquisarResumos(String sku, LocalDate hoje) {
		return repositorio.pesquisarResumos(sku, hoje);
	}
}
