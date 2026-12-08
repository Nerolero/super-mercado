package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa.devolucoes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucaoAoCdResumo;
import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucaoDeClienteResumo;
import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucoesRepositorioAplicacao;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinacaoDevolucao;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCd;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdRepositorio;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.GuiaDeDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.ItemDevolucaoAoCd;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.SituacaoDevolucaoAoCd;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeCliente;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteRepositorio;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.MotivoDevolucao;

interface DevolucaoDeClienteJpaRepository extends JpaRepository<DevolucaoDeClienteJpa, String> {
	List<DevolucaoDeClienteJpa> findByVenda(String venda);

	List<DevolucaoDeClienteJpa> findAllByOrderByRegistradaEmDesc();

	List<DevolucaoDeClienteJpa> findByRegistradaEmGreaterThanEqualAndRegistradaEmLessThanOrderByRegistradaEmDesc(
			LocalDateTime inicio, LocalDateTime fim);
}

interface DevolucaoAoCdJpaRepository extends JpaRepository<DevolucaoAoCdJpa, String> {
	List<DevolucaoAoCdJpa> findBySituacao(String situacao);

	List<DevolucaoAoCdJpa> findAllByOrderByAberturaDesc();
}

@Repository
class DevolucoesRepositorioImpl
		implements DevolucaoDeClienteRepositorio, DevolucaoAoCdRepositorio, DevolucoesRepositorioAplicacao {
	@Autowired
	DevolucaoDeClienteJpaRepository devolucoesDeCliente;

	@Autowired
	DevolucaoAoCdJpaRepository devolucoesAoCd;

	// ---------------------------------------------------------------- B2C

	@Override
	public void salvar(DevolucaoDeCliente devolucao) {
		var jpa = new DevolucaoDeClienteJpa();
		jpa.id = devolucao.getId().getValor();
		jpa.venda = devolucao.getVenda().getValor();
		jpa.sku = devolucao.getSku().getValor();
		jpa.lote = devolucao.getLote().getValor();
		jpa.quantidade = devolucao.getQuantidade();
		jpa.motivo = devolucao.getMotivo().name();
		jpa.registradaEm = devolucao.getRegistradaEm();
		jpa.destinacao = devolucao.getDestinacao() == null ? null : devolucao.getDestinacao().name();
		jpa.destinadaEm = devolucao.getDestinadaEm();
		devolucoesDeCliente.save(jpa);
	}

	@Override
	public Optional<DevolucaoDeCliente> obter(DevolucaoDeClienteId id) {
		return devolucoesDeCliente.findById(id.getValor()).map(DevolucoesRepositorioImpl::paraDominio);
	}

	@Override
	public List<DevolucaoDeCliente> pesquisarPorVenda(VendaId venda) {
		return devolucoesDeCliente.findByVenda(venda.getValor()).stream().map(DevolucoesRepositorioImpl::paraDominio)
				.toList();
	}

	@Override
	public List<DevolucaoDeClienteResumo> pesquisarDevolucoesDeCliente() {
		return devolucoesDeCliente.findAllByOrderByRegistradaEmDesc().stream().map(DevolucoesRepositorioImpl::paraResumo)
				.toList();
	}

	@Override
	public List<DevolucaoDeClienteResumo> pesquisarDevolucoesDeCliente(LocalDateTime inicio, LocalDateTime fim) {
		return devolucoesDeCliente
				.findByRegistradaEmGreaterThanEqualAndRegistradaEmLessThanOrderByRegistradaEmDesc(inicio, fim).stream()
				.map(DevolucoesRepositorioImpl::paraResumo).toList();
	}

	private static DevolucaoDeCliente paraDominio(DevolucaoDeClienteJpa jpa) {
		var destinacao = jpa.destinacao == null ? null : DestinacaoDevolucao.valueOf(jpa.destinacao);
		return new DevolucaoDeCliente(new DevolucaoDeClienteId(jpa.id), new VendaId(jpa.venda), new SkuId(jpa.sku),
				new LoteId(jpa.lote), jpa.quantidade, MotivoDevolucao.valueOf(jpa.motivo), jpa.registradaEm, destinacao,
				jpa.destinadaEm);
	}

	private static DevolucaoDeClienteResumo paraResumo(DevolucaoDeClienteJpa jpa) {
		return new DevolucaoDeClienteResumo(jpa.id, jpa.venda, jpa.sku, jpa.lote, jpa.quantidade, jpa.motivo,
				jpa.registradaEm, jpa.destinacao, jpa.destinadaEm);
	}

	// ---------------------------------------------------------------- B2B

	@Override
	public void salvar(DevolucaoAoCd devolucao) {
		var jpa = new DevolucaoAoCdJpa();
		jpa.id = devolucao.getId().getValor();
		jpa.motivo = devolucao.getMotivo();
		jpa.abertura = devolucao.getAbertura();
		jpa.situacao = devolucao.getSituacao().name();
		jpa.guiaNumero = devolucao.getGuia() == null ? null : devolucao.getGuia().getNumero();
		jpa.guiaData = devolucao.getGuia() == null ? null : devolucao.getGuia().getData();
		jpa.conclusao = devolucao.getConclusao();
		for (var item : devolucao.getItens()) {
			var itemJpa = new ItemDevolucaoAoCdJpa();
			itemJpa.lote = item.getLote().getValor();
			itemJpa.sku = item.getSku().getValor();
			itemJpa.quantidade = item.getQuantidade();
			jpa.itens.add(itemJpa);
		}
		devolucoesAoCd.save(jpa);
	}

	@Override
	public Optional<DevolucaoAoCd> obter(DevolucaoAoCdId id) {
		return devolucoesAoCd.findById(id.getValor()).map(DevolucoesRepositorioImpl::paraDominio);
	}

	@Override
	public List<DevolucaoAoCd> pesquisarAbertas() {
		return devolucoesAoCd.findBySituacao(SituacaoDevolucaoAoCd.ABERTA.name()).stream()
				.map(DevolucoesRepositorioImpl::paraDominio).toList();
	}

	@Override
	public List<DevolucaoAoCdResumo> pesquisarDevolucoesAoCd() {
		return devolucoesAoCd.findAllByOrderByAberturaDesc().stream().map(jpa -> new DevolucaoAoCdResumo(jpa.id,
				jpa.motivo, jpa.abertura, jpa.situacao, jpa.guiaNumero, jpa.guiaData, jpa.conclusao,
				jpa.itens.stream().mapToInt(i -> i.quantidade).sum(),
				jpa.itens.stream().map(i -> new DevolucaoAoCdResumo.Item(i.lote, i.sku, i.quantidade)).toList()))
				.toList();
	}

	private static DevolucaoAoCd paraDominio(DevolucaoAoCdJpa jpa) {
		var itens = jpa.itens.stream()
				.map(i -> new ItemDevolucaoAoCd(new LoteId(i.lote), new SkuId(i.sku), i.quantidade)).toList();
		var guia = jpa.guiaNumero == null ? null : new GuiaDeDevolucao(jpa.guiaNumero, jpa.guiaData);
		return new DevolucaoAoCd(new DevolucaoAoCdId(jpa.id), jpa.motivo, itens, jpa.abertura,
				SituacaoDevolucaoAoCd.valueOf(jpa.situacao), guia, jpa.conclusao);
	}
}
