package dev.supermercado.dominio.vendas_pdv.domain.model.aggregate;

import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.CodigoDeBarras;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.FormaPagamento;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.ItemVenda;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.SituacaoVenda;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.VendaId;
import dev.supermercado.comum.domain.event.DomainEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class VendaTest {

    private VendaId vendaId;
    private String caixa;
    private LocalDateTime abertura;

    @BeforeEach
    void setUp() {
        vendaId = new VendaId("V-0001");
        caixa = "Caixa 01";
        abertura = LocalDateTime.of(2026, 11, 18, 9, 0);
    }

    @Test
    @DisplayName("Deve criar venda aberta com total zero")
    void deveCriarVendaAberta() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        assertThat(venda.getId()).isEqualTo(vendaId);
        assertThat(venda.getCaixa()).isEqualTo(caixa);
        assertThat(venda.getSituacao()).isEqualTo(SituacaoVenda.ABERTA);
        assertThat(venda.getTotal()).isZero();
        assertThat(venda.getItens()).isEmpty();
        assertThat(venda.estaAberta()).isTrue();
    }

    @Test
    @DisplayName("Deve adicionar item e atualizar total")
    void deveAdicionarItem() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 2, new BigDecimal("3.65"));
        assertThat(venda.getItens()).hasSize(1);
        assertThat(venda.getTotal()).isEqualByComparingTo(new BigDecimal("7.30"));
        ItemVenda item = venda.getItens().get(0);
        assertThat(item.skuId()).isEqualTo("SKU-001");
        assertThat(item.loteId()).isEqualTo("LOTE-045");
        assertThat(item.quantidade()).isEqualTo(2);
        assertThat(item.precoCobrado()).isEqualByComparingTo(new BigDecimal("3.65"));
    }

    @Test
    @DisplayName("Deve rejeitar item com quantidade zero ou negativa")
    void deveRejeitarQuantidadeInvalida() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        assertThatThrownBy(() -> venda.adicionarItem("SKU-001", "LOTE-045", 0, new BigDecimal("5.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantidade deve ser maior que zero");
        assertThatThrownBy(() -> venda.adicionarItem("SKU-001", "LOTE-045", -1, new BigDecimal("5.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Deve rejeitar item com preço zero ou negativo")
    void deveRejeitarPrecoInvalido() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        assertThatThrownBy(() -> venda.adicionarItem("SKU-001", "LOTE-045", 1, BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Preço cobrado deve ser maior que zero");
        assertThatThrownBy(() -> venda.adicionarItem("SKU-001", "LOTE-045", 1, new BigDecimal("-1.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Deve rejeitar skuId vazio")
    void deveRejeitarSkuIdVazio() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        assertThatThrownBy(() -> venda.adicionarItem("", "LOTE-045", 1, new BigDecimal("5.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Deve somar múltiplos itens no total")
    void deveSomarVariosItens() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 2, new BigDecimal("3.65"));
        venda.adicionarItem("SKU-002", "LOTE-112", 1, new BigDecimal("21.90"));
        assertThat(venda.getTotal()).isEqualByComparingTo(new BigDecimal("29.20"));
    }

    @Test
    @DisplayName("Deve cancelar item e reduzir total")
    void deveCancelarItem() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 2, new BigDecimal("3.65"));
        venda.adicionarItem("SKU-002", "LOTE-112", 1, new BigDecimal("21.90"));
        venda.cancelarItem(0);
        assertThat(venda.getItens()).hasSize(1);
        assertThat(venda.getTotal()).isEqualByComparingTo(new BigDecimal("21.90"));
    }

    @Test
    @DisplayName("Deve rejeitar cancelamento de item inexistente")
    void deveRejeitarCancelarItemInexistente() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 1, new BigDecimal("5.00"));
        assertThatThrownBy(() -> venda.cancelarItem(5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Item não encontrado");
    }

    @Test
    @DisplayName("Deve fechar venda com forma de pagamento e gerar evento SellOutRegistrado")
    void deveFecharVenda() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 2, new BigDecimal("3.65"));
        venda.fechar(FormaPagamento.PIX);
        assertThat(venda.getSituacao()).isEqualTo(SituacaoVenda.CONCLUIDA);
        assertThat(venda.getFormaPagamento()).isEqualTo(FormaPagamento.PIX);
        assertThat(venda.estaAberta()).isFalse();
        List<DomainEvent> eventos = venda.retirarEventos();
        assertThat(eventos).hasSize(1);
        assertThat(eventos.get(0)).isInstanceOf(Venda.SellOutRegistrado.class);
        Venda.SellOutRegistrado evento = (Venda.SellOutRegistrado) eventos.get(0);
        assertThat(evento.valorTotal()).isEqualByComparingTo(new BigDecimal("7.30"));
        assertThat(evento.caixa()).isEqualTo("Caixa 01");
    }

    @Test
    @DisplayName("Deve rejeitar fechar venda sem itens")
    void deveRejeitarFecharSemItens() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        assertThatThrownBy(() -> venda.fechar(FormaPagamento.PIX))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Não fechar sem itens");
    }

    @Test
    @DisplayName("Deve rejeitar fechar venda sem forma de pagamento")
    void deveRejeitarFecharSemFormaPagamento() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 1, new BigDecimal("5.00"));
        assertThatThrownBy(() -> venda.fechar(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Escolha a forma de pagamento para fechar a venda");
    }

    @Test
    @DisplayName("Não deve permitir alterar venda já concluída")
    void naoDeveAlterarVendaConcluida() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 1, new BigDecimal("5.00"));
        venda.fechar(FormaPagamento.PIX);
        assertThatThrownBy(() -> venda.adicionarItem("SKU-002", "LOTE-112", 1, new BigDecimal("10.00")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Só é possível alterar venda aberta");
        assertThatThrownBy(() -> venda.cancelarItem(0))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Evento SellOutRegistrado deve conter dados da venda")
    void eventoSellOutDeveConterDados() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 3, new BigDecimal("10.00"));
        venda.fechar(FormaPagamento.DINHEIRO);
        Venda.SellOutRegistrado evento = (Venda.SellOutRegistrado) venda.retirarEventos().get(0);
        assertThat(evento.vendaId()).isEqualTo(vendaId);
        assertThat(evento.valorTotal()).isEqualByComparingTo(new BigDecimal("30.00"));
        assertThat(evento.quantidadeTotalItens()).isEqualTo(3);
        assertThat(evento.caixa()).isEqualTo("Caixa 01");
        assertThat(evento.ocorreuEm()).isEqualTo(abertura);
    }

    @Test
    @DisplayName("VendaId não deve aceitar valor nulo ou vazio")
    void vendaIdNaoDeveAceitarVazio() {
        assertThatThrownBy(() -> new VendaId(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new VendaId("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new VendaId("   ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("ItemVenda deve calcular subtotal corretamente")
    void itemVendaDeveCalcularSubtotal() {
        ItemVenda item = new ItemVenda("SKU-001", "LOTE-045", 5, new BigDecimal("4.00"));
        assertThat(item.subtotal()).isEqualByComparingTo(new BigDecimal("20.00"));
    }

    @Test
    @DisplayName("Consulta de código de barras deve funcionar")
    void consultaCodigoDeBarrasDeveFuncionar() {
        Venda venda = new Venda(vendaId, caixa, abertura);
        venda.adicionarItem("SKU-001", "LOTE-045", 1, new BigDecimal("5.00"));
        assertThat(venda.contemCodigoDeBarras(new CodigoDeBarras("SKU-001"))).isTrue();
        assertThat(venda.contemCodigoDeBarras(new CodigoDeBarras("SKU-999"))).isFalse();
    }
}