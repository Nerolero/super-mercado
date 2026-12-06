package br.edu.cesar.lotetag.application.estoque;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.edu.cesar.lotetag.domain.estoque.*;

public class ConsultarOrdemDeSaida {
    private final LoteRepository lotes;
    private final Clock relogio;

    public ConsultarOrdemDeSaida(LoteRepository lotes, Clock relogio) {
        this.lotes = lotes;
        this.relogio = relogio;
    }

    public List<LoteNaOrdem> executar() {
        LocalDate hoje = LocalDate.now(relogio);
        List<LoteNaOrdem> resultado = new ArrayList<>();
        int posicao = 1;
        for (Lote l : new OrdemDeSaida(lotes.buscarTodos(), hoje)) {
            resultado.add(new LoteNaOrdem(posicao++, l.getId().valor(), l.getNumero(), l.getProdutoId().valor(),
                    l.getQuantidade(), l.getValidade(), l.diasRestantes(hoje), l.status(hoje)));
        }
        return resultado;
    }

    public record LoteNaOrdem(int posicao, String loteId, String numero, String produtoId, int quantidade,
                              LocalDate validade, long diasRestantes, StatusLote status) {
    }
}
