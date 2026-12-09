package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.aplicacao.auditoria.AuditoriaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.auditoria.ExecucaoDeRegraResumo;
import br.edu.cesar.supermercado.aplicacao.motoredr.NotificacaoResumo;
import br.edu.cesar.supermercado.aplicacao.motoredr.RegraEdrRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.motoredr.RegraEdrResumo;
import br.edu.cesar.supermercado.aplicacao.motoredr.RegraEdrResumo.CondicaoResumo;
import br.edu.cesar.supermercado.dominio.motoredr.regra.CampoCondicao;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Condicao;
import br.edu.cesar.supermercado.dominio.motoredr.regra.ExecucaoDeRegra;
import br.edu.cesar.supermercado.dominio.motoredr.regra.ExecucaoDeRegraRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Gatilho;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Notificacao;
import br.edu.cesar.supermercado.dominio.motoredr.regra.NotificacaoRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Operador;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdr;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrId;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrRepositorio;
import br.edu.cesar.supermercado.dominio.motoredr.regra.SituacaoRegra;
import br.edu.cesar.supermercado.dominio.motoredr.regra.TipoConsequencia;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "REGRA_EDR")
class RegraEdrJpa {
	@Id
	String id;
	String nome;
	String gatilho;
	String consequencia;
	String situacao;
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "REGRA_EDR_CONDICAO", joinColumns = @JoinColumn(name = "REGRA_ID"))
	@OrderColumn(name = "ORDEM")
	List<CondicaoJpa> condicoes = new ArrayList<>();
}

@Embeddable
class CondicaoJpa {
	String campo;
	String operador;
	String valor;
}

@Entity
@Table(name = "NOTIFICACAO")
class NotificacaoJpa {
	@Id
	String id;
	String tipo;
	String texto;
	@Column(name = "REGRA_ID")
	String regra;
	@Column(name = "SKU_ID")
	String sku;
	@Column(name = "LOTE_ID")
	String lote;
	LocalDateTime criadaEm;
}

@Entity
@Table(name = "EXECUCAO_DE_REGRA")
class ExecucaoDeRegraJpa {
	@Id
	String id;
	@Column(name = "REGRA_ID")
	String regra;
	String nomeDaRegra;
	String gatilho;
	String evento;
	String consequencia;
	LocalDateTime dataHora;
}

interface RegraEdrJpaRepository extends JpaRepository<RegraEdrJpa, String> {
	List<RegraEdrJpa> findByGatilhoAndSituacao(String gatilho, String situacao);

	@Query("SELECT r FROM RegraEdrJpa r WHERE (:situacao IS NULL OR r.situacao = :situacao) ORDER BY r.nome")
	List<RegraEdrJpa> pesquisar(String situacao);
}

interface NotificacaoJpaRepository extends JpaRepository<NotificacaoJpa, String> {
	@Query("""
			SELECT n.criadaEm AS criadaEm, n.tipo AS tipo, n.texto AS texto, n.sku AS sku, n.lote AS lote
			  FROM NotificacaoJpa n ORDER BY n.criadaEm DESC""")
	List<NotificacaoResumo> pesquisarResumos(Pageable pagina);
}

interface ExecucaoDeRegraJpaRepository extends JpaRepository<ExecucaoDeRegraJpa, String> {
	@Query("""
			SELECT new br.edu.cesar.supermercado.aplicacao.auditoria.ExecucaoDeRegraResumo(
			       e.dataHora, e.nomeDaRegra, e.gatilho, e.evento, e.consequencia)
			  FROM ExecucaoDeRegraJpa e
			 WHERE e.dataHora >= :inicio AND e.dataHora < :fim
			 ORDER BY e.dataHora DESC""")
	List<ExecucaoDeRegraResumo> pesquisarExecucoes(LocalDateTime inicio, LocalDateTime fim);
}

/**
 * Persistência do Motor EDR (William). Também é a fonte real da Auditoria do EDR (substitui o AuditoriaEmMemoria).
 * Mapeamento feito aqui mesmo, sem mexer no JpaMapeador.
 */
@Repository
class RegraEdrRepositorioImpl implements RegraEdrRepositorio, ExecucaoDeRegraRepositorio, NotificacaoRepositorio,
		RegraEdrRepositorioAplicacao, AuditoriaRepositorioAplicacao {
	@Autowired
	RegraEdrJpaRepository regras;

	@Autowired
	NotificacaoJpaRepository notificacoes;

	@Autowired
	ExecucaoDeRegraJpaRepository execucoes;

	@Override
	public void salvar(RegraEdr regra) {
		var jpa = new RegraEdrJpa();
		jpa.id = regra.getId().getValor();
		jpa.nome = regra.getNome();
		jpa.gatilho = regra.getGatilho().name();
		jpa.consequencia = regra.getConsequencia().name();
		jpa.situacao = regra.getSituacao().name();
		for (var condicao : regra.getCondicoes()) {
			var c = new CondicaoJpa();
			c.campo = condicao.getCampo().name();
			c.operador = condicao.getOperador().name();
			c.valor = condicao.getValor();
			jpa.condicoes.add(c);
		}
		regras.save(jpa);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<RegraEdr> obter(RegraEdrId id) {
		return regras.findById(id.getValor()).map(RegraEdrRepositorioImpl::regra);
	}

	@Override
	@Transactional(readOnly = true)
	public List<RegraEdr> pesquisarAtivas(Gatilho gatilho) {
		return regras.findByGatilhoAndSituacao(gatilho.name(), SituacaoRegra.ATIVA.name()).stream()
				.map(RegraEdrRepositorioImpl::regra).toList();
	}

	@Override
	public void salvar(ExecucaoDeRegra execucao) {
		var jpa = new ExecucaoDeRegraJpa();
		jpa.id = execucao.getId();
		jpa.regra = execucao.getRegra().getValor();
		jpa.nomeDaRegra = execucao.getNomeDaRegra();
		jpa.gatilho = execucao.getGatilho().name();
		jpa.evento = execucao.getEvento();
		jpa.consequencia = execucao.getConsequencia();
		jpa.dataHora = execucao.getDataHora();
		execucoes.save(jpa);
	}

	@Override
	public void salvar(Notificacao notificacao) {
		var jpa = new NotificacaoJpa();
		jpa.id = notificacao.getId();
		jpa.tipo = notificacao.getTipo().name();
		jpa.texto = notificacao.getTexto();
		jpa.regra = notificacao.getRegra().getValor();
		jpa.sku = notificacao.getSku().getValor();
		jpa.lote = notificacao.getLote() == null ? null : notificacao.getLote().getValor();
		jpa.criadaEm = notificacao.getCriadaEm();
		notificacoes.save(jpa);
	}

	@Override
	@Transactional(readOnly = true)
	public List<RegraEdrResumo> pesquisarResumos(String situacao) {
		return regras.pesquisar(situacao).stream().map(RegraEdrRepositorioImpl::resumo).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<RegraEdrResumo> obterResumo(String id) {
		return regras.findById(id).map(RegraEdrRepositorioImpl::resumo);
	}

	@Override
	public List<NotificacaoResumo> pesquisarNotificacoes(int limite) {
		return notificacoes.pesquisarResumos(PageRequest.of(0, limite));
	}

	@Override
	public List<ExecucaoDeRegraResumo> pesquisarExecucoes(LocalDateTime inicio, LocalDateTime fim) {
		return execucoes.pesquisarExecucoes(inicio, fim);
	}

	private static RegraEdr regra(RegraEdrJpa jpa) {
		var condicoes = jpa.condicoes.stream().map(c -> new Condicao(CampoCondicao.valueOf(c.campo),
				Operador.valueOf(c.operador), c.valor)).toList();
		return new RegraEdr(new RegraEdrId(jpa.id), jpa.nome, Gatilho.valueOf(jpa.gatilho), condicoes,
				TipoConsequencia.valueOf(jpa.consequencia), SituacaoRegra.valueOf(jpa.situacao));
	}

	private static RegraEdrResumo resumo(RegraEdrJpa jpa) {
		return new RegraEdrResumo(jpa.id, jpa.nome, jpa.gatilho,
				jpa.condicoes.stream().map(c -> new CondicaoResumo(c.campo, c.operador, c.valor)).toList(),
				jpa.consequencia, jpa.situacao);
	}
}
