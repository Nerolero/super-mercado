package dev.supermercado.dominio.vendas_pdv.application.service;

import dev.supermercado.dominio.vendas_pdv.domain.model.aggregate.Venda;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.CodigoDeBarras;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.FormaPagamento;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.VendaId;
import dev.supermercado.dominio.vendas_pdv.domain.repository.VendaRepository;
import dev.supermercado.comum.domain.event.DomainEvent;
import dev.supermercado.comum.application.port.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.*;

class VendaServicoTest {

    private VendaRepository repo;
    private EventPublisher publisher;
    private VendaServico servico;

    @BeforeEach
    void setUp() {
        repo = new VendaRepositoryFake();
        publisher = new EventPublisherFake();
        servico = new VendaServico(repo, publisher);
    }

    @Test
    @DisplayName("Deve abrir venda e retornar VendaId")
    void deveAbrirVenda() {
        VendaId id = servico.abrirVenda("Caixa 01");
        assertThat(id).isNotNull();
        assertThat(id.valor()).startsWith("V-");
        assertThat(repo.buscarPorId(id)).isPresent();
        assertThat(repo.buscarPorId(id).get().estaAberta()).isTrue();
    }

    @Test
    @DisplayName("Deve adicionar item na venda aberta")
    void deveAdicionarItem() {
        VendaId id = servico.abrirVenda("Caixa 01");
        servico.adicionarItem(id, "SKU-001", "LOTE-045", 2, new BigDecimal("3.65"));
        Venda venda = repo.buscarPorId(id).get();
        assertThat(venda.getItens()).hasSize(1);
        assertThat(venda.getTotal()).isEqualByComparingTo(new BigDecimal("7.30"));
    }

    @Test
    @DisplayName("Deve cancelar item da venda aberta")
    void deveCancelarItem() {
        VendaId id = servico.abrirVenda("Caixa 01");
        servico.adicionarItem(id, "SKU-001", "LOTE-045", 2, new BigDecimal("3.65"));
        servico.cancelarItem(id, 0);
        Venda venda = repo.buscarPorId(id).get();
        assertThat(venda.getItens()).isEmpty();
        assertThat(venda.getTotal()).isZero();
    }

    @Test
    @DisplayName("Deve fechar venda, gerar evento e marcar como concluída")
    void deveFecharVenda() {
        VendaId id = servico.abrirVenda("Caixa 01");
        servico.adicionarItem(id, "SKU-001", "LOTE-045", 1, new BigDecimal("10.00"));
        servico.fecharVenda(id, FormaPagamento.PIX);
        Venda venda = repo.buscarPorId(id).get();
        assertThat(venda.getSituacao()).isEqualTo(venda.getSituacao().CONCLUIDA);
        assertThat(venda.getFormaPagamento()).isEqualTo(FormaPagamento.PIX);
        assertThat(publisher.eventosPublicados()).hasSize(1);
        assertThat(publisher.eventosPublicados().get(0)).isInstanceOf(Venda.SellOutRegistrado.class);
    }

    @Test
    @DisplayName("Deve rejeitar fechar venda inexistente")
    void deveRejeitarFecharVendaInexistente() {
        VendaId id = new VendaId("V-9999");
        assertThatThrownBy(() -> servico.fecharVenda(id, FormaPagamento.PIX))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Deve rejeitar adicionar item em venda inexistente")
    void deveRejeitarAdicionarItemVendaInexistente() {
        VendaId id = new VendaId("V-9999");
        assertThatThrownBy(() -> servico.adicionarItem(id, "SKU-001", "LOTE-045", 1, new BigDecimal("5.00")))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Deve listar vendas abertas")
    void deveListarVendasAbertas() {
        VendaId id1 = servico.abrirVenda("Caixa 01");
        VendaId id2 = servico.abrirVenda("Caixa 02");
        servico.fecharVenda(id1, FormaPagamento.PIX);
        assertThat(servico.vendasAbertas()).hasSize(1);
        assertThat(servico.vendasAbertas().get(0).getId()).isEqualTo(id2);
    }

    @Test
    @DisplayName("Deve retornar zero em consulta de preço (implementação simples)")
    void deveRetornarZeroNaConsultaPreco() {
        BigDecimal preco = servico.consultarPreco(new CodigoDeBarras("7891000100103"));
        assertThat(preco).isZero();
    }

    /* ==================== Fakes ==================== */

    static class VendaRepositoryFake implements VendaRepository {
        private final Map<VendaId, Venda> vendas = new ConcurrentHashMap<>();

        @Override
        public Venda salvar(Venda venda) {
            vendas.put(venda.getId(), venda);
            return venda;
        }

        @Override
        public Optional<Venda> buscarPorId(VendaId id) {
            return Optional.ofNullable(vendas.get(id));
        }

        @Override
        public List<Venda> pesquisarPorDia(LocalDate dia) {
            List<Venda> resultado = new ArrayList<>();
            for (Venda v : vendas.values()) {
                if (v.getAbertura().toLocalDate().equals(dia)) {
                    resultado.add(v);
                }
            }
            return resultado;
        }

        @Override
        public List<Venda> buscarAbertas() {
            List<Venda> resultado = new ArrayList<>();
            for (Venda v : vendas.values()) {
                if (v.estaAberta()) {
                    resultado.add(v);
                }
            }
            return resultado;
        }

        @Override
        public void excluir(VendaId id) {
            vendas.remove(id);
        }
    }

    static class EventPublisherFake implements EventPublisher {
        private final List<DomainEvent> eventos = new ArrayList<>();

        @Override
        public void publicar(DomainEvent evento) {
            eventos.add(evento);
        }

        @Override
        public void publicarTodos(List<DomainEvent> eventos) {
            this.eventos.addAll(eventos);
        }

        public List<DomainEvent> eventosPublicados() {
            return new ArrayList<>(eventos);
        }
    }
}