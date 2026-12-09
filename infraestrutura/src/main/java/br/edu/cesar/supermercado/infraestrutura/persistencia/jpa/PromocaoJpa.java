package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.comercial.PromocaoRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.comercial.PromocaoResumo;
import br.edu.cesar.supermercado.dominio.comercial.promocao.AlvoPromocao;
import br.edu.cesar.supermercado.dominio.comercial.promocao.Promocao;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoId;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoRepositorio;
import br.edu.cesar.supermercado.dominio.comercial.promocao.SituacaoPromocao;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PROMOCAO")
class PromocaoJpa {
	@Id
	String id;
	String nome;
	String alvo;
	@Column(name = "SKU_ID")
	String sku;
	@Column(name = "LOTE_ID")
	String lote;
	BigDecimal percentual;
	LocalDate inicio;
	LocalDate fim;
	String situacao;
}

interface PromocaoJpaRepository extends JpaRepository<PromocaoJpa, String> {
	// Leitura: junta a descrição do SKU e o número do lote (só ids entre contextos no modelo de escrita)
	String RESUMO = """
			SELECT p.id AS id, p.nome AS nome, p.alvo AS alvo, p.sku AS sku, s.descricao AS skuDescricao,
			       p.lote AS lote, l.numero AS loteNumero, p.percentual AS percentual, p.inicio AS inicio,
			       p.fim AS fim, p.situacao AS situacao
			  FROM PromocaoJpa p LEFT JOIN SkuJpa s ON s.id = p.sku LEFT JOIN LoteJpa l ON l.id = p.lote""";

	@Query(RESUMO + " WHERE (:situacao IS NULL OR p.situacao = :situacao) ORDER BY p.inicio DESC, p.nome")
	List<PromocaoResumo> pesquisarResumos(String situacao);

	@Query(RESUMO + " WHERE p.id = :id")
	Optional<PromocaoResumo> obterResumo(String id);

	List<PromocaoJpa> findBySkuAndSituacao(String sku, String situacao);
}

/** Mapeamento feito aqui mesmo, sem mexer no JpaMapeador. */
@Repository
class PromocaoRepositorioImpl implements PromocaoRepositorio, PromocaoRepositorioAplicacao {
	@Autowired
	PromocaoJpaRepository repositorio;

	@Override
	public void salvar(Promocao promocao) {
		var jpa = new PromocaoJpa();
		jpa.id = promocao.getId().getValor();
		jpa.nome = promocao.getNome();
		jpa.alvo = promocao.getAlvo().name();
		jpa.sku = promocao.getSku().getValor();
		jpa.lote = promocao.getLote() == null ? null : promocao.getLote().getValor();
		jpa.percentual = promocao.getPercentual();
		jpa.inicio = promocao.getInicio();
		jpa.fim = promocao.getFim();
		jpa.situacao = promocao.getSituacao().name();
		repositorio.save(jpa);
	}

	@Override
	public Optional<Promocao> obter(PromocaoId id) {
		return repositorio.findById(id.getValor()).map(PromocaoRepositorioImpl::promocao);
	}

	@Override
	public List<Promocao> pesquisarAtivas(SkuId sku) {
		return repositorio.findBySkuAndSituacao(sku.getValor(), SituacaoPromocao.ATIVA.name()).stream()
				.map(PromocaoRepositorioImpl::promocao).toList();
	}

	@Override
	public List<PromocaoResumo> pesquisarResumos(String situacao) {
		return repositorio.pesquisarResumos(situacao);
	}

	@Override
	public Optional<PromocaoResumo> obterResumo(String id) {
		return repositorio.obterResumo(id);
	}

	private static Promocao promocao(PromocaoJpa jpa) {
		return new Promocao(new PromocaoId(jpa.id), jpa.nome, AlvoPromocao.valueOf(jpa.alvo), new SkuId(jpa.sku),
				jpa.lote == null ? null : new LoteId(jpa.lote), jpa.percentual, jpa.inicio, jpa.fim,
				SituacaoPromocao.valueOf(jpa.situacao));
	}
}
