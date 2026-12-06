package br.edu.cesar.lotetag.domain.estoque;

public enum StatusLote {
    ATIVO("Ativo"), PERTO_DO_VENCIMENTO("Perto do vencimento"), VENCIDO("Vencido"),
    BLOQUEADO("Bloqueado"), EM_RECALL("Em recall"), ESGOTADO("Esgotado");

    private final String descricao;

    StatusLote(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
