package br.edu.cesar.lotetag.domain.qualidade;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/** Unidades de um lote afetado num local. O lote é de outro contexto: guardamos só o identificador. */
public class LoteAfetado {
    private final String loteId;
    private final String local;
    private final int aRecolher;
    private int recolhida;

    public LoteAfetado(String loteId, String local, int aRecolher, int recolhida) {
        exigir(preenchido(loteId), "Informe o lote afetado");
        exigir(preenchido(local), "Informe o local");
        exigir(aRecolher >= 0 && recolhida >= 0 && recolhida <= aRecolher, "O recolhido não pode passar do a recolher");
        this.loteId = loteId;
        this.local = local;
        this.aRecolher = aRecolher;
        this.recolhida = recolhida;
    }

    void recolher(int quantidade) {
        exigir(quantidade > 0, "A quantidade recolhida deve ser maior que zero");
        exigir(recolhida + quantidade <= aRecolher, "O recolhido não pode passar do a recolher");
        recolhida += quantidade;
    }

    public boolean concluido() { return recolhida == aRecolher; }

    public String getLoteId() { return loteId; }
    public String getLocal() { return local; }
    public int getARecolher() { return aRecolher; }
    public int getRecolhida() { return recolhida; }
}
