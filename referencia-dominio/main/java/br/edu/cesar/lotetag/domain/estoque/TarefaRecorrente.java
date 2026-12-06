package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;
import java.util.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/**
 * Raiz do agregado TarefaRecorrente. Guarda as tarefas que gerou, e por isso protege a regra
 * "cada lote recebe no máximo uma tarefa de cada tarefa recorrente".
 */
public class TarefaRecorrente {
    private final TarefaRecorrenteId id;
    private String nome;
    private CategoriaId categoriaId;
    private int gatilho;
    private Acao acao;
    private int percentualDesconto;
    private boolean ligada;
    private final List<Tarefa> tarefas = new ArrayList<>();

    public TarefaRecorrente(TarefaRecorrenteId id, String nome, CategoriaId categoriaId, int gatilho, Acao acao,
                            int percentualDesconto, boolean ligada, Collection<Tarefa> tarefas) {
        exigir(id != null, "Identificador da tarefa recorrente obrigatório");
        this.id = id;
        alterar(nome, categoriaId, gatilho, acao, percentualDesconto);
        this.ligada = ligada;
        this.tarefas.addAll(tarefas);
    }

    public static TarefaRecorrente criar(TarefaRecorrenteId id, String nome, CategoriaId categoriaId, int gatilho,
                                         Acao acao, int percentualDesconto) {
        return new TarefaRecorrente(id, nome, categoriaId, gatilho, acao, percentualDesconto, true, List.of());
    }

    public void alterar(String nome, CategoriaId categoriaId, int gatilho, Acao acao, int percentualDesconto) {
        exigir(preenchido(nome), "Informe o nome da tarefa recorrente");
        exigir(categoriaId != null, "Informe a categoria");
        exigir(gatilho >= 0, "O gatilho não pode ser negativo");
        exigir(acao != null, "Informe a ação");
        if (acao == Acao.APLICAR_DESCONTO) {
            exigir(percentualDesconto >= 1 && percentualDesconto <= 90, "O desconto deve estar entre 1% e 90%");
        }
        this.nome = nome.trim();
        this.categoriaId = categoriaId;
        this.gatilho = gatilho;
        this.acao = acao;
        this.percentualDesconto = acao == Acao.APLICAR_DESCONTO ? percentualDesconto : 0;
    }

    public void ligar() { ligada = true; }

    public void desligar() { ligada = false; }

    /**
     * Gera uma tarefa para cada lote da categoria que atingiu o gatilho (validade − gatilho ≤ hoje ≤ validade),
     * desde que o lote não esteja bloqueado, em recall ou esgotado e ainda não tenha tarefa desta regra.
     */
    public List<Tarefa> gerarTarefas(Collection<Lote> lotesDaCategoria, LocalDate hoje) {
        if (!ligada) return List.of();
        List<Tarefa> novas = new ArrayList<>();
        for (Lote lote : lotesDaCategoria) {
            LocalDate diaDoGatilho = lote.getValidade().minusDays(gatilho);
            boolean atingiu = !hoje.isBefore(diaDoGatilho) && !hoje.isAfter(lote.getValidade());
            boolean jaTem = tarefas.stream().anyMatch(t -> t.getLoteId().equals(lote.getId()));
            if (atingiu && !jaTem && !lote.impedido(hoje)) {
                Tarefa t = new Tarefa(new TarefaId(id.valor() + "/" + lote.getId().valor()), lote.getId(), diaDoGatilho, null);
                tarefas.add(t);
                novas.add(t);
            }
        }
        return novas;
    }

    /** Marca como feita e executa a ação (Strategy). */
    public void marcarComoFeita(TarefaId tarefaId, LocalDate hoje, ExecutorDeAcoes executor) {
        Tarefa tarefa = tarefas.stream().filter(t -> t.getId().equals(tarefaId)).findFirst()
                .orElseThrow(() -> new br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException("Tarefa não encontrada"));
        tarefa.concluir(hoje);
        acao.estrategia().executar(tarefa, this, hoje, executor);
    }

    public String descricaoDaTarefa() {
        return acao.estrategia().descricaoDaTarefa(this);
    }

    public Optional<Tarefa> tarefaDoLote(LoteId loteId) {
        return tarefas.stream().filter(t -> t.getLoteId().equals(loteId)).findFirst();
    }

    public TarefaRecorrenteId getId() { return id; }
    public String getNome() { return nome; }
    public CategoriaId getCategoriaId() { return categoriaId; }
    public int getGatilho() { return gatilho; }
    public Acao getAcao() { return acao; }
    public int getPercentualDesconto() { return percentualDesconto; }
    public boolean isLigada() { return ligada; }
    public List<Tarefa> getTarefas() { return Collections.unmodifiableList(tarefas); }
}
