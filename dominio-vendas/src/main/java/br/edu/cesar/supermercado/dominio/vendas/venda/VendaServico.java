package br.edu.cesar.supermercado.dominio.vendas.venda;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

/**
 * Frente de caixa. Cada item sai do lote da ordem de saída FEFO, pelo preço final daquele lote; se o primeiro
 * lote não tem unidades suficientes, o restante sai do próximo. Ao fechar, publica SellOutRegistrado.
 * INV-VENDA-4 Lote VENCIDO, ESGOTADO ou EM_QUARENTENA não é vendido (docs/dominio.md §4.2 regra 2).
 * INV-VENDA-5 A quantidade não passa do saldo do SKU (soma dos lotes ativos) menos o que já está na venda.
 */
public class VendaServico {
	private final VendaRepositorio repositorio;
	private final ConsultaDeSkuParaVenda skus;
	private final ConsultaDeLotesParaVenda lotes;
	private final ConsultaDePrecoFinal precos;
	private final EventoBarramento barramento;

	public VendaServico(VendaRepositorio repositorio, ConsultaDeSkuParaVenda skus, ConsultaDeLotesParaVenda lotes,
			ConsultaDePrecoFinal precos, EventoBarramento barramento) {
		notNull(repositorio, "O repositório de vendas não pode ser nulo");
		notNull(skus, "A consulta de SKUs não pode ser nula");
		notNull(lotes, "A consulta de lotes não pode ser nula");
		notNull(precos, "A consulta de preço final não pode ser nula");
		notNull(barramento, "O barramento de eventos não pode ser nulo");
		this.repositorio = repositorio;
		this.skus = skus;
		this.lotes = lotes;
		this.precos = precos;
		this.barramento = barramento;
	}

	public void abrir(VendaId id, UsuarioId operador, LocalDateTime agora) {
		notNull(id, "O id da venda não pode ser nulo");
		notNull(operador, "O operador de caixa não pode ser nulo");
		notNull(agora, "A data não pode ser nula");
		isTrue(repositorio.obter(id).isEmpty(), "Já existe uma venda com este id");
		repositorio.salvar(new Venda(id, operador, agora));
	}

	public void adicionarItem(VendaId vendaId, Gtin gtin, int quantidade, LocalDateTime agora) {
		notNull(vendaId, "O id da venda não pode ser nulo");
		notNull(gtin, "O GTIN não pode ser nulo");
		notNull(agora, "A data não pode ser nula");
		isTrue(quantidade > 0, "A quantidade deve ser maior que zero");

		var venda = obter(vendaId);
		var sku = obterSku(gtin);
		var hoje = agora.toLocalDate();
		var vendaveis = lotes.pesquisarOrdemDeSaida(sku.id()).stream().filter(lote -> lote.vendavelEm(hoje))
				.filter(lote -> saldo(venda, lote) > 0).toList();
		validState(!vendaveis.isEmpty(), "%s: nenhum lote disponível para venda", sku.descricao());
		var disponivel = vendaveis.stream().mapToInt(lote -> saldo(venda, lote)).sum();
		validState(quantidade <= disponivel, "Estoque disponível insuficiente");

		var restante = quantidade;
		for (var lote : vendaveis) {
			var quantidadeDoLote = Math.min(restante, saldo(venda, lote));
			var precoFinal = precos.obter(sku.id(), lote.id(), hoje);
			venda.adicionarItem(new ItemVenda(sku.id(), lote.id(), sku.descricao(), quantidadeDoLote, precoFinal));
			restante -= quantidadeDoLote;
			if (restante == 0) {
				break;
			}
		}
		repositorio.salvar(venda);
	}

	public void cancelarItem(VendaId vendaId, int indice) {
		notNull(vendaId, "O id da venda não pode ser nulo");
		var venda = obter(vendaId);
		venda.cancelarItem(indice);
		repositorio.salvar(venda);
	}

	public void fechar(VendaId vendaId, FormaPagamento forma, LocalDateTime agora) {
		notNull(vendaId, "O id da venda não pode ser nulo");
		var venda = obter(vendaId);
		var evento = venda.fechar(forma, agora);
		repositorio.salvar(venda);
		barramento.postar(evento);
	}

	public void cancelar(VendaId vendaId) {
		notNull(vendaId, "O id da venda não pode ser nulo");
		var venda = obter(vendaId);
		venda.cancelar();
		repositorio.salvar(venda);
	}

	/** Consulta o preço final sem vender: preço do primeiro lote da ordem de saída que pode ser vendido. */
	public BigDecimal consultarPreco(Gtin gtin, LocalDateTime agora) {
		notNull(gtin, "O GTIN não pode ser nulo");
		notNull(agora, "A data não pode ser nula");
		var sku = obterSku(gtin);
		var hoje = agora.toLocalDate();
		var lote = lotes.pesquisarOrdemDeSaida(sku.id()).stream().filter(l -> l.vendavelEm(hoje)).findFirst()
				.orElseThrow(() -> new IllegalStateException(sku.descricao() + ": nenhum lote disponível para venda"));
		return precos.obter(sku.id(), lote.id(), hoje);
	}

	private SkuParaVenda obterSku(Gtin gtin) {
		var sku = skus.obterPorGtin(gtin)
				.orElseThrow(() -> new IllegalArgumentException("Nenhum SKU com o GTIN " + gtin));
		validState(sku.ativo(), "SKU inativo não é vendido");
		return sku;
	}

	private static int saldo(Venda venda, LoteParaVenda lote) {
		return lote.quantidade() - venda.quantidadeDoLote(lote.id());
	}

	private Venda obter(VendaId id) {
		return repositorio.obter(id).orElseThrow(() -> new IllegalArgumentException("Venda não encontrada"));
	}
}
