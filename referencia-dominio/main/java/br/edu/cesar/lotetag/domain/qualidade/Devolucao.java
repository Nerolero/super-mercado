package br.edu.cesar.lotetag.domain.qualidade;

import java.time.LocalDate;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/**
 * Raiz do agregado Devolução, sempre ligada a uma compra e a um produto recebido nela.
 * A situação só avança: Aberta → Enviada ao fornecedor → Concluída.
 */
public class Devolucao {
    private final DevolucaoId id;
    private final String compraId;
    private final String produtoId;
    private final String loteId;
    private final int quantidade;
    private final MotivoDevolucao motivo;
    private final String observacao;
    private final LocalDate data;
    private SituacaoDevolucao situacao;

    public Devolucao(DevolucaoId id, String compraId, String produtoId, String loteId, int quantidade,
                     MotivoDevolucao motivo, String observacao, LocalDate data, SituacaoDevolucao situacao) {
        exigir(id != null, "Identificador da devolução obrigatório");
        exigir(preenchido(compraId), "A devolução precisa estar ligada a uma compra");
        exigir(preenchido(produtoId), "Informe o produto");
        exigir(motivo != null, "Informe o motivo");
        exigir(quantidade > 0, "A quantidade deve ser maior que zero");
        exigir(data != null && situacao != null, "Devolução incompleta");
        this.id = id;
        this.compraId = compraId;
        this.produtoId = produtoId;
        this.loteId = loteId;
        this.quantidade = quantidade;
        this.motivo = motivo;
        this.observacao = observacao;
        this.data = data;
        this.situacao = situacao;
    }

    /**
     * @param recebido     unidades do produto que chegaram na compra
     * @param jaDevolvido  unidades do mesmo produto e compra já devolvidas antes
     */
    public static Devolucao registrar(DevolucaoId id, String compraId, String produtoId, String loteId, int quantidade,
                                      MotivoDevolucao motivo, String observacao, LocalDate data,
                                      int recebido, int jaDevolvido) {
        exigir(motivo != null, "Informe o motivo");
        int maximo = recebido - jaDevolvido;
        exigir(quantidade <= maximo, "Máximo permitido: " + maximo + " (recebido " + recebido
                + " − já devolvido " + jaDevolvido + ")");
        return new Devolucao(id, compraId, produtoId, loteId, quantidade, motivo, observacao, data,
                SituacaoDevolucao.ABERTA);
    }

    public void marcarComoEnviada() {
        avancarPara(SituacaoDevolucao.ENVIADA_AO_FORNECEDOR);
    }

    public void concluir() {
        avancarPara(SituacaoDevolucao.CONCLUIDA);
    }

    public void avancarPara(SituacaoDevolucao nova) {
        exigir(nova != null && nova.ordinal() == situacao.ordinal() + 1, "A situação da devolução só avança");
        situacao = nova;
    }

    public DevolucaoId getId() { return id; }
    public String getCompraId() { return compraId; }
    public String getProdutoId() { return produtoId; }
    public String getLoteId() { return loteId; }
    public int getQuantidade() { return quantidade; }
    public MotivoDevolucao getMotivo() { return motivo; }
    public String getObservacao() { return observacao; }
    public LocalDate getData() { return data; }
    public SituacaoDevolucao getSituacao() { return situacao; }
}
