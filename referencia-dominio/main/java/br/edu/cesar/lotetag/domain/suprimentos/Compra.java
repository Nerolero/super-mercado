package br.edu.cesar.lotetag.domain.suprimentos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/**
 * Raiz do agregado Compra. A situação só avança: Pendente → Recebida ou Pendente → Cancelada.
 * O fornecedor é referenciado só pelo identificador.
 */
public class Compra {
    private final CompraId id;
    private final FornecedorId fornecedorId;
    private LocalDateTime entregaPrevista;
    private SituacaoCompra situacao;
    private List<ItemCompra> itens;
    private final Map<String, Integer> quantidadesRecebidas;
    private int falta;

    private Compra(CompraId id, FornecedorId fornecedorId, LocalDateTime entregaPrevista, List<ItemCompra> itens,
                   SituacaoCompra situacao, Map<String, Integer> quantidadesRecebidas, int falta) {
        exigir(id != null, "Número da compra obrigatório");
        exigir(fornecedorId != null, "Informe o fornecedor");
        exigir(entregaPrevista != null, "Informe a entrega prevista");
        validarItens(itens);
        this.id = id;
        this.fornecedorId = fornecedorId;
        this.entregaPrevista = entregaPrevista;
        this.itens = List.copyOf(itens);
        this.situacao = situacao;
        this.quantidadesRecebidas = new HashMap<>(quantidadesRecebidas);
        this.falta = falta;
    }

    public static Compra criar(CompraId id, FornecedorId fornecedorId, LocalDateTime entregaPrevista, List<ItemCompra> itens) {
        return new Compra(id, fornecedorId, entregaPrevista, itens, SituacaoCompra.PENDENTE, Map.of(), 0);
    }

    /** Usado só pela persistência para remontar uma compra já existente. */
    public static Compra reconstituir(CompraId id, FornecedorId fornecedorId, LocalDateTime entregaPrevista,
                                      List<ItemCompra> itens, SituacaoCompra situacao,
                                      Map<String, Integer> quantidadesRecebidas, int falta) {
        return new Compra(id, fornecedorId, entregaPrevista, itens, situacao, quantidadesRecebidas, falta);
    }

    private static void validarItens(List<ItemCompra> itens) {
        exigir(itens != null && !itens.isEmpty(), "A compra precisa ter ao menos um item");
        Set<String> produtos = new HashSet<>();
        for (ItemCompra item : itens) {
            exigir(produtos.add(item.produtoId()), "O mesmo produto aparece duas vezes na compra");
        }
    }

    public void alterar(LocalDateTime entregaPrevista, List<ItemCompra> itens) {
        exigir(situacao == SituacaoCompra.PENDENTE, "Só compra pendente pode ser editada");
        exigir(entregaPrevista != null, "Informe a entrega prevista");
        validarItens(itens);
        this.entregaPrevista = entregaPrevista;
        this.itens = List.copyOf(itens);
    }

    public void cancelar() {
        exigir(situacao == SituacaoCompra.PENDENTE, "Só compra pendente pode ser cancelada");
        situacao = SituacaoCompra.CANCELADA;
    }

    /** Chamado pela conferência de recebimento ao concluir. */
    void marcarComoRecebida(Map<String, Integer> recebidas, int falta) {
        exigir(situacao == SituacaoCompra.PENDENTE, "Só compra pendente pode ser conferida");
        this.quantidadesRecebidas.clear();
        this.quantidadesRecebidas.putAll(recebidas);
        this.falta = falta;
        this.situacao = SituacaoCompra.RECEBIDA;
    }

    public BigDecimal custoTotal() {
        return itens.stream().map(ItemCompra::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Optional<ItemCompra> item(String produtoId) {
        return itens.stream().filter(i -> i.produtoId().equals(produtoId)).findFirst();
    }

    /** Quantidade aceita na conferência (vira lote). Zero se o item foi avariado ou recusado. */
    public int quantidadeRecebida(String produtoId) {
        return quantidadesRecebidas.getOrDefault(produtoId, 0);
    }

    public CompraId getId() { return id; }
    public FornecedorId getFornecedorId() { return fornecedorId; }
    public LocalDateTime getEntregaPrevista() { return entregaPrevista; }
    public SituacaoCompra getSituacao() { return situacao; }
    public List<ItemCompra> getItens() { return itens; }
    public Map<String, Integer> getQuantidadesRecebidas() { return Collections.unmodifiableMap(quantidadesRecebidas); }
    public int getFalta() { return falta; }
}
