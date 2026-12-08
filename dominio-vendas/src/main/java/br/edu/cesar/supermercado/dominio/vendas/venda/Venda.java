package br.edu.cesar.supermercado.dominio.vendas.venda;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SellOutRegistrado;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

/**
 * Venda (raiz do agregado): o que o cliente leva no caixa; tem itens, total e forma de pagamento.
 * INV-VENDA-1 Só a venda ABERTA recebe ou perde itens.
 * INV-VENDA-2 Fechar exige ao menos um item e a forma de pagamento.
 * INV-VENDA-3 Ao fechar, a venda emite o Cupom e devolve o evento SellOutRegistrado.
 */
public class Venda {
	private final VendaId id;
	private final UsuarioId operador;
	private final LocalDateTime abertura;
	private SituacaoVenda situacao;
	private final List<ItemVenda> itens;
	private FormaPagamento formaPagamento;
	private Cupom cupom;

	/** Abre uma venda nova. */
	public Venda(VendaId id, UsuarioId operador, LocalDateTime abertura) {
		this(id, operador, abertura, SituacaoVenda.ABERTA, List.of(), null, null);
	}

	/** Reconstrói uma venda já existente (repositório). */
	public Venda(VendaId id, UsuarioId operador, LocalDateTime abertura, SituacaoVenda situacao,
			List<ItemVenda> itens, FormaPagamento formaPagamento, Cupom cupom) {
		notNull(id, "O id da venda não pode ser nulo");
		notNull(operador, "O operador de caixa não pode ser nulo");
		notNull(abertura, "A abertura da venda não pode ser nula");
		notNull(situacao, "A situação da venda não pode ser nula");
		notNull(itens, "Os itens da venda não podem ser nulos");
		if (situacao == SituacaoVenda.CONCLUIDA) {
			isTrue(!itens.isEmpty() && formaPagamento != null && cupom != null,
					"Venda concluída precisa de itens, forma de pagamento e cupom");
		}
		this.id = id;
		this.operador = operador;
		this.abertura = abertura;
		this.situacao = situacao;
		this.itens = new ArrayList<>(itens);
		this.formaPagamento = formaPagamento;
		this.cupom = cupom;
	}

	public void adicionarItem(ItemVenda item) {
		exigirAberta();
		notNull(item, "O item não pode ser nulo");
		itens.add(item);
	}

	/** Cancela um item antes de fechar a venda. O índice começa em 0. */
	public ItemVenda cancelarItem(int indice) {
		exigirAberta();
		isTrue(indice >= 0 && indice < itens.size(), "Item não encontrado na venda");
		return itens.remove(indice);
	}

	/** Unidades deste lote que já estão na venda (ainda não baixadas no lote). */
	public int quantidadeDoLote(LoteId lote) {
		return itens.stream().filter(item -> item.getLote().equals(lote)).mapToInt(ItemVenda::getQuantidade).sum();
	}

	public SellOutRegistrado fechar(FormaPagamento forma, LocalDateTime fechamento) {
		exigirAberta();
		notNull(forma, "Escolha a forma de pagamento para fechar a venda");
		notNull(fechamento, "A data de fechamento não pode ser nula");
		validState(!itens.isEmpty(), "A venda não tem itens");
		situacao = SituacaoVenda.CONCLUIDA;
		formaPagamento = forma;
		cupom = new Cupom(id, fechamento);
		var vendidos = itens.stream()
				.map(item -> new SellOutRegistrado.Item(item.getSku(), item.getLote(), item.getQuantidade()))
				.toList();
		return new SellOutRegistrado(id, vendidos, fechamento);
	}

	/** Desiste da venda aberta (o cliente não levou nada). */
	public void cancelar() {
		exigirAberta();
		situacao = SituacaoVenda.CANCELADA;
	}

	private void exigirAberta() {
		validState(situacao == SituacaoVenda.ABERTA, "A venda não está aberta");
	}

	public VendaId getId() {
		return id;
	}

	public UsuarioId getOperador() {
		return operador;
	}

	public LocalDateTime getAbertura() {
		return abertura;
	}

	public SituacaoVenda getSituacao() {
		return situacao;
	}

	public List<ItemVenda> getItens() {
		return Collections.unmodifiableList(itens);
	}

	public FormaPagamento getFormaPagamento() {
		return formaPagamento;
	}

	/** Cupom da venda; nulo enquanto a venda não for fechada. */
	public Cupom getCupom() {
		return cupom;
	}

	public BigDecimal getTotal() {
		return itens.stream().map(ItemVenda::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2,
				RoundingMode.HALF_EVEN);
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Venda outra && id.equals(outra.id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return id.toString();
	}
}
