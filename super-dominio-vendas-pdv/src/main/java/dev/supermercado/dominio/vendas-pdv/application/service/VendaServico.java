package dev.supermercado.dominio.vendas_pdv.application.service;

import dev.supermercado.dominio.vendas_pdv.domain.model.aggregate.Venda;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.CodigoDeBarras;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.FormaPagamento;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.VendaId;
import dev.supermercado.dominio.vendas_pdv.domain.port.ConsultaPrecoCatalogo;
import dev.supermercado.dominio.vendas_pdv.domain.port.ConsultaStatusLote;
import dev.supermercado.dominio.vendas_pdv.domain.repository.VendaRepository;
import dev.supermercado.comum.domain.event.DomainEvent;
import dev.supermercado.comum.application.port.EventPublisher;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Caso de uso: Venda no PDV (Sell-out). Dono: Tomás.
 * Orquestra a abertura, adição de itens, fechamento e consulta de preço.
 * Referências a outros contextos (SkuId, LoteId) são apenas Strings.
 * Não importa classes de outros contextos — apenas portas (interfaces) de saída.
 */
public class VendaServico {

    private final VendaRepository vendaRepository;
    private final EventPublisher eventPublisher;
    private final ConsultaPrecoCatalogo consultaPrecoCatalogo;
    private final ConsultaStatusLote consultaStatusLote;

    public VendaServico(
            VendaRepository vendaRepository,
            EventPublisher eventPublisher,
            ConsultaPrecoCatalogo consultaPrecoCatalogo,
            ConsultaStatusLote consultaStatusLote) {
        this.vendaRepository = vendaRepository;
        this.eventPublisher = eventPublisher;
        this.consultaPrecoCatalogo = consultaPrecoCatalogo;
        this.consultaStatusLote = consultaStatusLote;
    }

    public VendaId abrirVenda(String caixa) {
        VendaId id = new VendaId("V-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        Venda venda = new Venda(id, caixa, LocalDateTime.now());
        vendaRepository.salvar(venda);
        return id;
    }

    public void adicionarItem(VendaId vendaId, String skuId, String loteId, int quantidade, BigDecimal precoCobrado) {
        Venda venda = vendaRepository.buscarPorId(vendaId)
                .orElseThrow(() -> new IllegalStateException("Venda não encontrada: " + vendaId.valor()));

        // Regra de negócio: lote em quarentena, bloqueado ou em recall não pode ser vendido
        if (consultaStatusLote.estaEmQuarentena(loteId)) {
            throw new IllegalStateException("Lote " + loteId + " está em quarentena e não pode ser vendido");
        }
        if (consultaStatusLote.estaBloqueado(loteId)) {
            throw new IllegalStateException("Lote " + loteId + " está bloqueado e não pode ser vendido");
        }
        if (consultaStatusLote.estaEmRecall(loteId)) {
            throw new IllegalStateException("Lote " + loteId + " está em recall e não pode ser vendido");
        }

        venda.adicionarItem(skuId, loteId, quantidade, precoCobrado);
        vendaRepository.salvar(venda);
    }

    public void cancelarItem(VendaId vendaId, int indiceItem) {
        Venda venda = vendaRepository.buscarPorId(vendaId)
                .orElseThrow(() -> new IllegalStateException("Venda não encontrada: " + vendaId.valor()));
        venda.cancelarItem(indiceItem);
        vendaRepository.salvar(venda);
    }

    public void fecharVenda(VendaId vendaId, FormaPagamento formaPagamento) {
        Venda venda = vendaRepository.buscarPorId(vendaId)
                .orElseThrow(() -> new IllegalStateException("Venda não encontrada: " + vendaId.valor()));
        venda.fechar(formaPagamento);
        vendaRepository.salvar(venda);

        // Publica eventos de domínio (ex: SellOutRegistrado para o Motor EDR)
        List<DomainEvent> eventos = venda.retirarEventos();
        for (DomainEvent evento : eventos) {
            eventPublisher.publicar(evento);
        }
    }

    public BigDecimal consultarPreco(CodigoDeBarras codigo) {
        // Consulta de preço sem vender - delega para o contexto Catalogo via porta
        // Implementação em memória retorna ZERO até o Catalogo estar pronto
        return consultaPrecoCatalogo.consultarPreco(codigo);
    }

    public List<Venda> vendasAbertas() {
        return vendaRepository.buscarAbertas();
    }

    public List<Venda> vendasPorDia(LocalDate dia) {
        return vendaRepository.pesquisarPorDia(dia);
    }
}
