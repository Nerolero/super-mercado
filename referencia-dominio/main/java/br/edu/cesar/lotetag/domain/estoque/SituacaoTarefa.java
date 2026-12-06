package br.edu.cesar.lotetag.domain.estoque;

public enum SituacaoTarefa {
    A_FAZER("A fazer"), FEITA("Feita"), ATRASADA("Atrasada");

    private final String descricao;

    SituacaoTarefa(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
