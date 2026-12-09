package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.LoteResumo;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.MovimentacaoDeLoteResumo;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.SituacaoLote;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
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
	// D60: EM_QUARENTENA, DEVOLVIDO ou DESCARTADO; nula = situação calculada (INV-LOTE-9)
	String situacao;
	// INV-LOTE-12: movimentações de inventário, na ordem em que foram aplicadas
	@ElementCollection
	@CollectionTable(name = "MOVIMENTACAO_LOTE", joinColumns = @JoinColumn(name = "LOTE_ID"))
	@OrderColumn(name = "ORDEM")
	List<MovimentacaoDeLoteJpa> movimentacoes = new ArrayList<>();
}

/** Movimentação (VO) do lote: AJUSTE, BAIXA, VENDA, DEVOLUCAO_AO_CD, RETORNO_DE_CLIENTE ou DESCARTE; motivo só na BAIXA. */
@Embeddable
class MovimentacaoDeLoteJpa {
	String tipo;
	int quantidade;
	String motivo;
}

interface LoteJpaRepository extends JpaRepository<LoteJpa, String> {
	boolean existsByNumeroAndSku(String numero, String sku);

	List<LoteJpa> findBySku(String sku);

	List<LoteJpa> findBySituacao(String situacao);

	// Mesma regra de Lote.situacao (situação registrada, senão INV-LOTE-9), repetida aqui só para a leitura (D40)
	@Query("""
			SELECT l.id AS id, l.numero AS numero, l.sku AS sku, l.validade AS validade, l.quantidade AS quantidade,
			       CASE WHEN l.situacao IS NOT NULL THEN l.situacao
			            WHEN l.quantidade = 0 THEN 'ESGOTADO'
			            WHEN l.validade < :hoje THEN 'VENCIDO'
			            ELSE 'ATIVO' END AS situacao
			  FROM LoteJpa l
			 WHERE l.sku = :sku
			 ORDER BY l.validade, l.numero""")
	List<LoteResumo> pesquisarResumos(String sku, LocalDate hoje);

	@Query("""
			SELECT m.tipo AS tipo, m.quantidade AS quantidade, m.motivo AS motivo
			  FROM LoteJpa l JOIN l.movimentacoes m
			 WHERE l.id = :lote
			 ORDER BY INDEX(m)""")
	List<MovimentacaoDeLoteResumo> pesquisarMovimentacoes(String lote);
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

	// L8: o mapeamento percorre a coleção lazy de movimentações
	@Override
	@Transactional(readOnly = true)
	public Optional<Lote> obter(LoteId id) {
		return repositorio.findById(id.getValor()).map(jpa -> mapeador.map(jpa, Lote.class));
	}

	@Override
	public boolean existePorNumero(String numero, SkuId sku) {
		return repositorio.existsByNumeroAndSku(numero, sku.getValor());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Lote> pesquisarPorSku(SkuId sku) {
		return repositorio.findBySku(sku.getValor()).stream().map(jpa -> mapeador.map(jpa, Lote.class)).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Lote> pesquisarEmQuarentena() {
		return repositorio.findBySituacao(SituacaoLote.EM_QUARENTENA.name()).stream()
				.map(jpa -> mapeador.map(jpa, Lote.class)).toList();
	}

	@Override
	public List<LoteResumo> pesquisarResumos(String sku, LocalDate hoje) {
		return repositorio.pesquisarResumos(sku, hoje);
	}

	@Override
	public List<MovimentacaoDeLoteResumo> pesquisarMovimentacoes(String lote) {
		return repositorio.pesquisarMovimentacoes(lote);
	}
}
