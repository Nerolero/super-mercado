package br.edu.cesar.supermercado.dominio.devolucoes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.ConsultaDeLotesParaDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCd;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdRepositorio;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.LoteParaDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.SituacaoDevolucaoAoCd;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.ConsultaDeVendaOriginal;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeCliente;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteRepositorio;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.VendaOriginal;

/** Repositório em memória dos cenários de Devoluções; também faz o papel de Vendas e de Rastreabilidade. */
class RepositorioDeDevolucoes implements DevolucaoDeClienteRepositorio, DevolucaoAoCdRepositorio,
		ConsultaDeVendaOriginal, ConsultaDeLotesParaDevolucao {
	final Map<DevolucaoDeClienteId, DevolucaoDeCliente> devolucoesDeCliente = new LinkedHashMap<>();
	final Map<DevolucaoAoCdId, DevolucaoAoCd> devolucoesAoCd = new LinkedHashMap<>();
	final Map<VendaId, VendaOriginal> vendas = new HashMap<>();
	final Map<LoteId, LoteParaDevolucao> lotes = new LinkedHashMap<>();

	@Override
	public void salvar(DevolucaoDeCliente devolucao) {
		devolucoesDeCliente.put(devolucao.getId(), devolucao);
	}

	@Override
	public Optional<DevolucaoDeCliente> obter(DevolucaoDeClienteId id) {
		return Optional.ofNullable(devolucoesDeCliente.get(id));
	}

	@Override
	public List<DevolucaoDeCliente> pesquisarPorVenda(VendaId venda) {
		return devolucoesDeCliente.values().stream().filter(d -> d.getVenda().equals(venda)).toList();
	}

	@Override
	public void salvar(DevolucaoAoCd devolucao) {
		devolucoesAoCd.put(devolucao.getId(), devolucao);
	}

	@Override
	public Optional<DevolucaoAoCd> obter(DevolucaoAoCdId id) {
		return Optional.ofNullable(devolucoesAoCd.get(id));
	}

	@Override
	public List<DevolucaoAoCd> pesquisarAbertas() {
		return devolucoesAoCd.values().stream().filter(d -> d.getSituacao() == SituacaoDevolucaoAoCd.ABERTA)
				.toList();
	}

	@Override
	public Optional<VendaOriginal> obter(VendaId venda) {
		return Optional.ofNullable(vendas.get(venda));
	}

	@Override
	public Optional<LoteParaDevolucao> obter(LoteId lote) {
		return Optional.ofNullable(lotes.get(lote));
	}

	@Override
	public List<LoteParaDevolucao> pesquisarEmQuarentena() {
		return lotes.values().stream().filter(LoteParaDevolucao::emQuarentena).toList();
	}

	void adicionarItem(VendaId venda, VendaOriginal.ItemVendido item) {
		var atual = vendas.get(venda);
		var itens = new ArrayList<>(atual.itens());
		itens.add(item);
		vendas.put(venda, new VendaOriginal(venda, atual.data(), atual.concluida(), itens));
	}
}
