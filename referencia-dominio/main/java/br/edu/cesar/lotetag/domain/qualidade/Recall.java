package br.edu.cesar.lotetag.domain.qualidade;

import java.util.*;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/**
 * Raiz do agregado Recall. A etapa só avança: Registrado → Bloqueado → Recolhendo → Encerrado.
 * O número do comunicado é único (verificado no caso de uso).
 */
public class Recall {
    private final RecallId id;
    private final String numero;
    private final OrigemRecall origem;
    private final TipoRecall tipo;
    private final String produtoId;
    private final String motivo;
    private final Gravidade gravidade;
    private EtapaRecall etapa;
    private final List<LoteAfetado> lotesAfetados;
    private DestinoFinal destinoFinal;

    public Recall(RecallId id, String numero, OrigemRecall origem, TipoRecall tipo, String produtoId, String motivo,
                  Gravidade gravidade, EtapaRecall etapa, List<LoteAfetado> lotesAfetados, DestinoFinal destinoFinal) {
        exigir(id != null, "Identificador do recall obrigatório");
        exigir(preenchido(numero), "Informe o número do comunicado");
        exigir(origem != null, "Informe a origem");
        exigir(tipo != null, "Informe o tipo");
        exigir(preenchido(produtoId), "Informe o produto");
        exigir(preenchido(motivo), "Informe o motivo");
        exigir(gravidade != null, "Informe a gravidade");
        exigir(lotesAfetados != null && !lotesAfetados.isEmpty(), "Selecione ao menos um lote afetado");
        this.id = id;
        this.numero = numero.trim();
        this.origem = origem;
        this.tipo = tipo;
        this.produtoId = produtoId;
        this.motivo = motivo;
        this.gravidade = gravidade;
        this.etapa = etapa;
        this.lotesAfetados = new ArrayList<>(lotesAfetados);
        this.destinoFinal = destinoFinal;
    }

    public static Recall registrar(RecallId id, String numero, OrigemRecall origem, TipoRecall tipo, String produtoId,
                                   String motivo, Gravidade gravidade, List<LoteAfetado> lotesAfetados) {
        return new Recall(id, numero, origem, tipo, produtoId, motivo, gravidade, EtapaRecall.REGISTRADO,
                lotesAfetados, null);
    }

    /** Chamado depois que o caso de uso bloqueou os lotes no Estoque (bloqueio em cascata). */
    public void marcarLotesBloqueados() {
        exigir(etapa == EtapaRecall.REGISTRADO, "Os lotes deste recall já foram bloqueados");
        etapa = EtapaRecall.BLOQUEADO;
    }

    public void registrarRecolhimento(String loteId, String local, int quantidade) {
        exigir(etapa == EtapaRecall.BLOQUEADO || etapa == EtapaRecall.RECOLHENDO, "Bloqueie os lotes antes de recolher");
        LoteAfetado afetado = lotesAfetados.stream()
                .filter(a -> a.getLoteId().equals(loteId) && a.getLocal().equalsIgnoreCase(local)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Local não pertence a este recall"));
        afetado.recolher(quantidade);
        etapa = EtapaRecall.RECOLHENDO;
    }

    public void definirDestino(DestinoFinal destino) {
        exigir(etapa != EtapaRecall.ENCERRADO, "Recall encerrado não pode ser alterado");
        exigir(destino != null, "Escolha o destino final");
        this.destinoFinal = destino;
    }

    public void encerrar() {
        exigir(etapa != EtapaRecall.ENCERRADO, "Recall já encerrado");
        boolean tudoRecolhido = lotesAfetados.stream().allMatch(LoteAfetado::concluido);
        exigir(tudoRecolhido && destinoFinal != null, "Para encerrar, recolha todas as unidades e escolha o destino final");
        etapa = EtapaRecall.ENCERRADO;
    }

    public int totalARecolher() { return lotesAfetados.stream().mapToInt(LoteAfetado::getARecolher).sum(); }

    public int totalRecolhido() { return lotesAfetados.stream().mapToInt(LoteAfetado::getRecolhida).sum(); }

    public RecallId getId() { return id; }
    public String getNumero() { return numero; }
    public OrigemRecall getOrigem() { return origem; }
    public TipoRecall getTipo() { return tipo; }
    public String getProdutoId() { return produtoId; }
    public String getMotivo() { return motivo; }
    public Gravidade getGravidade() { return gravidade; }
    public EtapaRecall getEtapa() { return etapa; }
    public List<LoteAfetado> getLotesAfetados() { return Collections.unmodifiableList(lotesAfetados); }
    public DestinoFinal getDestinoFinal() { return destinoFinal; }
}
