package dev.supermercado.dominio.vendas_pdv.domain.model.aggregate;

import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.CodigoDeBarras;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.FormaPagamento;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.ItemVenda;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.SituacaoVenda;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.VendaId;
import dev.supermercado.comum.domain.event.DomainEvent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Raiz do agregado Venda (PDV). Dono do contexto: Tomás (VendaId).
 * Regras:
 * - Só avança: ABERTA → CONCLUIDA ou ABERTA → CANCELADA
 * - Venda fechada não é cancelada nesta versão
 * - Item pode ser cancelado apenas antes de fechar
 * - Referências a SKU e Lote são apenas Strings (sem acoplamento a outros contextos)
 */
public class Venda {
    private final VendaId id;
    private final String caixa;
    private final LocalDateTime abertura;
    private SituacaoVenda situacao;
    private final List<ItemVenda> itens;
    private FormaPagamento formaPagamento;
    private BigDecimal total;

    private final List<DomainEvent> eventos = new ArrayList<>();

    public Venda(VendaId id, String caixa, LocalDateTime abertura) {
        if (id == null) throw new IllegalArgumentException("VendaId é obrigatório");
        if (caixa == null || caixa.isBlank()) throw new IllegalArgumentException("Caixa é obrigatório");
        if (abertura == null) throw new IllegalArgumentException("Abertura é obrigatória");
        this.id = id;
        this.caixa = caixa;
        this.abertura = abertura;
        this.situacao = SituacaoVenda.ABERTA;
        this.itens = new ArrayList<>();
        this.total = BigDecimal.ZERO;
    }

    public void adicionarItem(String skuId, String loteId, int quantidade, BigDecimal precoCobrado) {
        exigirAberta();
        ItemVenda item = new ItemVenda(skuId, loteId, quantidade, precoCobrado);
        itens.add(item);
        recalcularTotal();
    }

    public void cancelarItem(int indice) {
        exigirAberta();
        if (indice < 0 || indice >= itens.size()) {
            throw new IllegalArgumentException("Item não encontrado");
        }
        itens.remove(indice);
        recalcularTotal();
    }

    public void fechar(FormaPagamento forma) {
        exigirAberta();
        if (itens.isEmpty()) {
            throw new IllegalStateException("Não fechar sem itens");
        }
        if (forma == null) {
            throw new IllegalArgumentException("Escolha a forma de pagamento para fechar a venda");
        }
        this.formaPagamento = forma;
        this.situacao = SituacaoVenda.CONCLUIDA;
        publicarEvento(new SellOutRegistrado(id, this));
    }

    public BigDecimal total() {
        return total;
    }

    private void recalcularTotal() {
        this.total = itens.stream()
                .map(ItemVenda::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void exigirAberta() {
        if (situacao != SituacaoVenda.ABERTA) {
            throw new IllegalStateException("Só é possível alterar venda aberta");
        }
    }

    private void publicarEvento(DomainEvent evento) {
        eventos.add(evento);
    }

    public List<DomainEvent> retirarEventos() {
        List<DomainEvent> copia = new ArrayList<>(eventos);
        eventos.clear();
        return copia;
    }

    public VendaId getId() { return id; }
    public String getCaixa() { return caixa; }
    public LocalDateTime getAbertura() { return abertura; }
    public SituacaoVenda getSituacao() { return situacao; }
    public List<ItemVenda> getItens() { return Collections.unmodifiableList(itens); }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public BigDecimal getTotal() { return total; }

    public boolean estaAberta() {
        return situacao == SituacaoVenda.ABERTA;
    }

    public boolean contemCodigoDeBarras(CodigoDeBarras codigo) {
        return itens.stream().anyMatch(i -> i.skuId().equals(codigo.valor()));
    }

    public Optional<ItemVenda> itemPorIndice(int indice) {
        if (indice < 0 || indice >= itens.size()) return Optional.empty();
        return Optional.of(itens.get(indice));
    }

    /**
     * Evento de domínio: SellOutRegistrado.
     * Publicado quando a venda é fechada. Alimenta o Motor EDR de outro contexto.
     */
    public record SellOutRegistrado(
            VendaId vendaId,
            Venda venda
    ) implements DomainEvent {
        public String caixa() {
            return venda.caixa;
        }

        public LocalDateTime ocorreuEm() {
            return venda.abertura;
        }

        public BigDecimal valorTotal() {
            return venda.total;
        }

        public int quantidadeTotalItens() {
            return venda.itens.stream()
                    .mapToInt(ItemVenda::quantidade)
                    .sum();
        }
    }
}
