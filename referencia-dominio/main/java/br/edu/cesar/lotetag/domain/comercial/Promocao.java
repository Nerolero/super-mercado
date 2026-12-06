package br.edu.cesar.lotetag.domain.comercial;

import java.time.LocalDate;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/**
 * Raiz do agregado Promoção. Desconto de 1% a 90%. O status vem da data de referência:
 * Agendada antes do início, Ativa na vigência, Encerrada depois do fim ou quando o gerente encerra,
 * Cancelada quando o gerente cancela uma agendada.
 */
public class Promocao {
    private final PromocaoId id;
    private String nome;
    private final Alvo alvo;
    private int percentual;
    private Vigencia vigencia;
    private final OrigemPromocao origem;
    private boolean encerrada;
    private boolean cancelada;

    public Promocao(PromocaoId id, String nome, Alvo alvo, int percentual, Vigencia vigencia, OrigemPromocao origem,
                    boolean encerrada, boolean cancelada) {
        exigir(id != null, "Identificador da promoção obrigatório");
        exigir(alvo != null, "Informe o alvo");
        exigir(origem != null, "Informe a origem");
        this.id = id;
        this.alvo = alvo;
        this.origem = origem;
        definir(nome, percentual, vigencia);
        this.encerrada = encerrada;
        this.cancelada = cancelada;
    }

    public static Promocao criar(PromocaoId id, String nome, Alvo alvo, int percentual, Vigencia vigencia,
                                 OrigemPromocao origem) {
        return new Promocao(id, nome, alvo, percentual, vigencia, origem, false, false);
    }

    private void definir(String nome, int percentual, Vigencia vigencia) {
        exigir(preenchido(nome), "Informe o nome da promoção");
        exigir(percentual >= 1 && percentual <= 90, "O desconto deve estar entre 1% e 90%");
        exigir(vigencia != null, "Informe a vigência");
        this.nome = nome.trim();
        this.percentual = percentual;
        this.vigencia = vigencia;
    }

    public StatusPromocao status(LocalDate hoje) {
        if (cancelada) return StatusPromocao.CANCELADA;
        if (encerrada || hoje.isAfter(vigencia.fim())) return StatusPromocao.ENCERRADA;
        if (hoje.isBefore(vigencia.inicio())) return StatusPromocao.AGENDADA;
        return StatusPromocao.ATIVA;
    }

    /** Vale no dia informado (nem cancelada, nem encerrada, dentro da vigência). */
    public boolean valeEm(LocalDate dia) {
        return !cancelada && !encerrada && vigencia.contem(dia);
    }

    /** Ainda pode valer em algum dia da vigência informada (usado na regra de uma promoção por lote). */
    public boolean concorreCom(Vigencia outra) {
        return !cancelada && !encerrada && vigencia.sobrepoe(outra);
    }

    public void editar(String nome, int percentual, Vigencia vigencia, LocalDate hoje) {
        exigir(origem == OrigemPromocao.MANUAL, "Promoção gerada por tarefa recorrente não é editada, só encerrada");
        StatusPromocao s = status(hoje);
        exigir(s == StatusPromocao.AGENDADA || s == StatusPromocao.ATIVA, "Só promoção agendada ou ativa pode ser editada");
        definir(nome, percentual, vigencia);
    }

    public void encerrar(LocalDate hoje) {
        exigir(status(hoje) == StatusPromocao.ATIVA, "Só promoção ativa pode ser encerrada");
        encerrada = true;
    }

    public void cancelar(LocalDate hoje) {
        exigir(status(hoje) == StatusPromocao.AGENDADA, "Só promoção agendada pode ser cancelada");
        cancelada = true;
    }

    public PromocaoId getId() { return id; }
    public String getNome() { return nome; }
    public Alvo getAlvo() { return alvo; }
    public int getPercentual() { return percentual; }
    public Vigencia getVigencia() { return vigencia; }
    public OrigemPromocao getOrigem() { return origem; }
    public boolean isEncerrada() { return encerrada; }
    public boolean isCancelada() { return cancelada; }
}
