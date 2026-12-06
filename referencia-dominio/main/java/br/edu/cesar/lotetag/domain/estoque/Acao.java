package br.edu.cesar.lotetag.domain.estoque;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

/** A ação escolhida na tarefa recorrente; cada uma aponta para a sua estratégia. */
public enum Acao {
    RETIRAR_DA_PRATELEIRA("Retirar da prateleira", new Acoes.SomenteRegistro("Retirar da prateleira")),
    REVISAR_O_LOTE("Revisar o lote", new Acoes.SomenteRegistro("Revisar o lote")),
    APLICAR_DESCONTO("Aplicar desconto", new Acoes.AplicarDesconto()),
    BLOQUEAR_LOTE("Bloquear lote", new Acoes.BloquearLote());

    private final String descricao;
    private final EstrategiaDeAcao estrategia;

    Acao(String descricao, EstrategiaDeAcao estrategia) {
        this.descricao = descricao;
        this.estrategia = estrategia;
    }

    public String getDescricao() { return descricao; }

    public EstrategiaDeAcao estrategia() { return estrategia; }

    public static Acao deDescricao(String descricao) {
        return Arrays.stream(values()).filter(a -> a.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Ação desconhecida: " + descricao));
    }
}
