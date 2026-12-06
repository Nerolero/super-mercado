package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.comercial.*;

public class PromocaoRepositoryEmMemoria extends RepositorioEmMemoria<PromocaoId, Promocao> implements PromocaoRepository {
    public PromocaoRepositoryEmMemoria() { super(Promocao::getId); }

    @Override public Optional<Promocao> buscarPorId(PromocaoId id) { return porId(id); }
    @Override public List<Promocao> buscarPorAlvo(TipoAlvo tipo, String referenciaId) { return onde(p -> p.getAlvo().tipo() == tipo && p.getAlvo().referenciaId().equals(referenciaId)); }
    @Override public List<Promocao> buscarTodas() { return todos(); }
}
