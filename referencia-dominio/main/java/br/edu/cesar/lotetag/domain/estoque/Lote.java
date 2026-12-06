package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/**
 * Raiz do agregado Lote. Só nasce da conferência de uma compra ({@link #receber}).
 * O status é calculado a partir da data de referência ("hoje"): em recall e bloqueado
 * prevalecem; depois esgotado; depois vencido, perto do vencimento (7 dias ou menos) e ativo.
 */
public class Lote {
    public static final int DIAS_PERTO_DO_VENCIMENTO = 7;

    private final LoteId id;
    private final String numero;
    private final ProdutoId produtoId;
    private final String compraId;
    private final LocalDate dataEntrega;
    private final LocalDate validade;
    private final int quantidadeRecebida;
    private int quantidade;
    private boolean bloqueado;
    private String motivoBloqueio;
    private boolean emRecall;
    private final EnumMap<Local, Integer> locais = new EnumMap<>(Local.class);
    private final transient List<StatusDoLoteAlterado> eventos = new ArrayList<>();

    private Lote(LoteId id, String numero, ProdutoId produtoId, String compraId, LocalDate dataEntrega,
                 LocalDate validade, int quantidadeRecebida, int quantidade, boolean bloqueado,
                 String motivoBloqueio, boolean emRecall, Map<Local, Integer> locais) {
        exigir(id != null, "Identificador do lote obrigatório");
        exigir(preenchido(compraId), "Lote só nasce da conferência de uma compra");
        exigir(produtoId != null, "Informe o produto");
        exigir(preenchido(numero), "Informe o número do lote");
        exigir(validade != null, "Informe a validade");
        exigir(dataEntrega != null, "Informe a data de entrega");
        exigir(quantidadeRecebida > 0, "A quantidade do lote deve ser maior que zero");
        this.id = id;
        this.numero = numero.trim();
        this.produtoId = produtoId;
        this.compraId = compraId;
        this.dataEntrega = dataEntrega;
        this.validade = validade;
        this.quantidadeRecebida = quantidadeRecebida;
        this.quantidade = quantidade;
        this.bloqueado = bloqueado;
        this.motivoBloqueio = motivoBloqueio;
        this.emRecall = emRecall;
        this.locais.putAll(locais);
    }

    /** Fábrica usada pela conferência de recebimento. */
    public static Lote receber(LoteId id, String numero, ProdutoId produtoId, String compraId, LocalDate dataEntrega,
                               LocalDate validade, int quantidade, Local local) {
        exigir(local != null, "Informe o local de entrada");
        return new Lote(id, numero, produtoId, compraId, dataEntrega, validade, quantidade, quantidade,
                false, null, false, Map.of(local, quantidade));
    }

    /** Usado só pela persistência para remontar um lote já existente. */
    public static Lote reconstituir(LoteId id, String numero, ProdutoId produtoId, String compraId,
                                    LocalDate dataEntrega, LocalDate validade, int quantidadeRecebida,
                                    int quantidade, boolean bloqueado, String motivoBloqueio, boolean emRecall,
                                    Map<Local, Integer> locais) {
        return new Lote(id, numero, produtoId, compraId, dataEntrega, validade, quantidadeRecebida, quantidade,
                bloqueado, motivoBloqueio, emRecall, locais);
    }

    public long diasRestantes(LocalDate hoje) {
        return ChronoUnit.DAYS.between(hoje, validade);
    }

    public StatusLote status(LocalDate hoje) {
        if (emRecall) return StatusLote.EM_RECALL;
        if (bloqueado) return StatusLote.BLOQUEADO;
        if (quantidade == 0) return StatusLote.ESGOTADO;
        long dias = diasRestantes(hoje);
        if (dias < 0) return StatusLote.VENCIDO;
        if (dias <= DIAS_PERTO_DO_VENCIMENTO) return StatusLote.PERTO_DO_VENCIMENTO;
        return StatusLote.ATIVO;
    }

    /** Entra no estoque disponível e na ordem de saída FEFO. */
    public boolean disponivelParaSaida(LocalDate hoje) {
        StatusLote s = status(hoje);
        return s == StatusLote.ATIVO || s == StatusLote.PERTO_DO_VENCIMENTO;
    }

    /** Vencido, bloqueado, em recall ou esgotado: fora de promoções e de tarefas. */
    public boolean impedido(LocalDate hoje) {
        return !disponivelParaSaida(hoje);
    }

    public void bloquear(String motivo, LocalDate hoje) {
        exigir(!emRecall, "Lote em recall já está fora de venda");
        exigir(!bloqueado, "Lote já está bloqueado");
        exigir(preenchido(motivo), "Informe o motivo do bloqueio");
        StatusLote antes = status(hoje);
        bloqueado = true;
        motivoBloqueio = motivo.trim();
        registrarMudanca(antes, hoje);
    }

    public void colocarEmRecall(LocalDate hoje) {
        exigir(!emRecall, "Lote já está em recall");
        StatusLote antes = status(hoje);
        emRecall = true;
        registrarMudanca(antes, hoje);
    }

    public void descartar(int quantidadeDescartada, MotivoDescarte motivo, LocalDate hoje) {
        exigir(!emRecall, "Lote em recall é tratado pelo recall");
        exigir(motivo != null, "Informe o motivo do descarte");
        exigir(quantidadeDescartada > 0, "A quantidade do descarte deve ser maior que zero");
        exigir(quantidadeDescartada <= quantidade, "O descarte não pode ser maior que a quantidade do lote");
        StatusLote antes = status(hoje);
        retirar(quantidadeDescartada);
        registrarMudanca(antes, hoje);
    }

    /** Saída de unidades por devolução ao fornecedor. */
    public void devolver(int quantidadeDevolvida, LocalDate hoje) {
        exigir(quantidadeDevolvida > 0, "A quantidade devolvida deve ser maior que zero");
        exigir(quantidadeDevolvida <= quantidade, "A devolução não pode ser maior que a quantidade do lote");
        StatusLote antes = status(hoje);
        retirar(quantidadeDevolvida);
        registrarMudanca(antes, hoje);
    }

    /** Redistribui as unidades entre os locais. A soma deve ser igual à quantidade do lote. */
    public void alterarLocais(Map<Local, Integer> novosLocais) {
        exigir(!bloqueado && !emRecall, "Lote bloqueado ou em recall não pode ser editado");
        exigir(novosLocais != null && novosLocais.values().stream().allMatch(q -> q != null && q >= 0),
                "Quantidade por local não pode ser negativa");
        int soma = novosLocais.values().stream().mapToInt(Integer::intValue).sum();
        exigir(soma == quantidade, "A soma dos locais deve ser igual à quantidade do lote (" + quantidade + ")");
        locais.clear();
        novosLocais.forEach((l, q) -> { if (q > 0) locais.put(l, q); });
    }

    private void retirar(int unidades) {
        quantidade -= unidades;
        int restante = unidades;
        for (Local local : Local.values()) {
            int noLocal = locais.getOrDefault(local, 0);
            int tirar = Math.min(noLocal, restante);
            if (noLocal - tirar == 0) locais.remove(local); else locais.put(local, noLocal - tirar);
            restante -= tirar;
        }
    }

    private void registrarMudanca(StatusLote antes, LocalDate hoje) {
        StatusLote depois = status(hoje);
        if (antes != depois) {
            eventos.add(new StatusDoLoteAlterado(id, produtoId, antes, depois, hoje));
        }
    }

    /** Devolve e limpa os eventos acumulados desde a última publicação. */
    public List<StatusDoLoteAlterado> retirarEventos() {
        List<StatusDoLoteAlterado> copia = List.copyOf(eventos);
        eventos.clear();
        return copia;
    }

    public LoteId getId() { return id; }
    public String getNumero() { return numero; }
    public ProdutoId getProdutoId() { return produtoId; }
    public String getCompraId() { return compraId; }
    public LocalDate getDataEntrega() { return dataEntrega; }
    public LocalDate getValidade() { return validade; }
    public int getQuantidadeRecebida() { return quantidadeRecebida; }
    public int getQuantidade() { return quantidade; }
    public boolean isBloqueado() { return bloqueado; }
    public String getMotivoBloqueio() { return motivoBloqueio; }
    public boolean isEmRecall() { return emRecall; }
    public Map<Local, Integer> getLocais() { return Collections.unmodifiableMap(locais); }
}
