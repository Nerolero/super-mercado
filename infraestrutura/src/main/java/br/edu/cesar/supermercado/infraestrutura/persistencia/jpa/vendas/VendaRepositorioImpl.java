package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa.vendas;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.vendas.ItemVendaResumo;
import br.edu.cesar.supermercado.aplicacao.vendas.VendaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.vendas.VendaResumo;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.vendas.venda.Cupom;
import br.edu.cesar.supermercado.dominio.vendas.venda.FormaPagamento;
import br.edu.cesar.supermercado.dominio.vendas.venda.ItemVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.SituacaoVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.Venda;
import br.edu.cesar.supermercado.dominio.vendas.venda.VendaRepositorio;

interface VendaJpaRepository extends JpaRepository<VendaJpa, String> {
	List<VendaJpa> findByAberturaGreaterThanEqualAndAberturaLessThanOrderByAberturaDesc(LocalDateTime inicio,
			LocalDateTime fim);
}

@Repository
class VendaRepositorioImpl implements VendaRepositorio, VendaRepositorioAplicacao {
	@Autowired
	VendaJpaRepository repositorio;

	@Override
	public void salvar(Venda venda) {
		var jpa = new VendaJpa();
		jpa.id = venda.getId().getValor();
		jpa.operador = venda.getOperador().getValor();
		jpa.abertura = venda.getAbertura();
		jpa.situacao = venda.getSituacao().name();
		jpa.formaPagamento = venda.getFormaPagamento() == null ? null : venda.getFormaPagamento().name();
		jpa.cupomEmitidoEm = venda.getCupom() == null ? null : venda.getCupom().getEmitidoEm();
		for (var item : venda.getItens()) {
			var itemJpa = new ItemVendaJpa();
			itemJpa.sku = item.getSku().getValor();
			itemJpa.lote = item.getLote().getValor();
			itemJpa.descricao = item.getDescricao();
			itemJpa.quantidade = item.getQuantidade();
			itemJpa.precoFinal = item.getPrecoFinal();
			jpa.itens.add(itemJpa);
		}
		repositorio.save(jpa);
	}

	@Override
	public Optional<Venda> obter(VendaId id) {
		return repositorio.findById(id.getValor()).map(VendaRepositorioImpl::paraDominio);
	}

	@Override
	public Optional<VendaResumo> obterResumo(String id) {
		return repositorio.findById(id).map(VendaRepositorioImpl::paraResumo);
	}

	@Override
	public List<VendaResumo> pesquisarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
		return repositorio.findByAberturaGreaterThanEqualAndAberturaLessThanOrderByAberturaDesc(inicio, fim).stream()
				.map(VendaRepositorioImpl::paraResumo).toList();
	}

	private static Venda paraDominio(VendaJpa jpa) {
		var id = new VendaId(jpa.id);
		var itens = jpa.itens.stream().map(i -> new ItemVenda(new SkuId(i.sku), new LoteId(i.lote), i.descricao,
				i.quantidade, i.precoFinal)).toList();
		var forma = jpa.formaPagamento == null ? null : FormaPagamento.valueOf(jpa.formaPagamento);
		var cupom = jpa.cupomEmitidoEm == null ? null : new Cupom(id, jpa.cupomEmitidoEm);
		return new Venda(id, new UsuarioId(jpa.operador), jpa.abertura, SituacaoVenda.valueOf(jpa.situacao), itens,
				forma, cupom);
	}

	private static VendaResumo paraResumo(VendaJpa jpa) {
		var venda = paraDominio(jpa);
		var itens = venda.getItens().stream().map(i -> new ItemVendaResumo(i.getSku().getValor(),
				i.getLote().getValor(), i.getDescricao(), i.getQuantidade(), i.getPrecoFinal(), i.getSubtotal()))
				.toList();
		return new VendaResumo(jpa.id, jpa.operador, jpa.abertura, jpa.situacao, jpa.formaPagamento,
				venda.getTotal(), jpa.cupomEmitidoEm, itens);
	}
}
