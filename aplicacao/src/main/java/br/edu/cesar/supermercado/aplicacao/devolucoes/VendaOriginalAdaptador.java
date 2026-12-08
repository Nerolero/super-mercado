package br.edu.cesar.supermercado.aplicacao.devolucoes;

import static org.apache.commons.lang3.Validate.notNull;

import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.ConsultaDeVendaOriginal;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.VendaOriginal;
import br.edu.cesar.supermercado.dominio.vendas.venda.SituacaoVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.VendaRepositorio;

/** Traduz a Venda (contexto Vendas) para o que Devoluções precisa, sem Devoluções conhecer a classe Venda. */
public class VendaOriginalAdaptador implements ConsultaDeVendaOriginal {
	private final VendaRepositorio vendas;

	public VendaOriginalAdaptador(VendaRepositorio vendas) {
		notNull(vendas, "O repositório de vendas não pode ser nulo");
		this.vendas = vendas;
	}

	@Override
	public Optional<VendaOriginal> obter(VendaId id) {
		return vendas.obter(id).map(venda -> {
			var concluida = venda.getSituacao() == SituacaoVenda.CONCLUIDA;
			var data = concluida ? venda.getCupom().getEmitidoEm().toLocalDate() : venda.getAbertura().toLocalDate();
			var itens = venda.getItens().stream()
					.map(item -> new VendaOriginal.ItemVendido(item.getSku(), item.getLote(), item.getQuantidade()))
					.toList();
			return new VendaOriginal(venda.getId(), data, concluida, itens);
		});
	}
}
