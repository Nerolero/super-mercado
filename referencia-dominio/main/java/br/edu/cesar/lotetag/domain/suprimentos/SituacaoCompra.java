package br.edu.cesar.lotetag.domain.suprimentos;

public enum SituacaoCompra {
    PENDENTE("Pendente"), RECEBIDA("Recebida"), CANCELADA("Cancelada");

    private final String descricao;

    SituacaoCompra(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
