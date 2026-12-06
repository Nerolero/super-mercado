package br.edu.cesar.lotetag.infrastructure.memoria;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.qualidade.*;

public class DevolucaoRepositoryEmMemoria extends RepositorioEmMemoria<DevolucaoId, Devolucao> implements DevolucaoRepository {
    private int ultimoNumero = 0;

    public DevolucaoRepositoryEmMemoria() { super(Devolucao::getId); }

    @Override public Optional<Devolucao> buscarPorId(DevolucaoId id) { return porId(id); }

    @Override
    public int quantidadeJaDevolvida(String compraId, String produtoId) {
        return onde(d -> d.getCompraId().equals(compraId) && d.getProdutoId().equals(produtoId)).stream()
                .mapToInt(Devolucao::getQuantidade).sum();
    }

    @Override
    public List<Devolucao> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return onde(d -> !d.getData().isBefore(inicio) && !d.getData().isAfter(fim));
    }

    @Override public DevolucaoId proximoNumero() { return new DevolucaoId(String.format("DV-%03d", ++ultimoNumero)); }

    public List<Devolucao> buscarTodas() { return todos(); }
}
