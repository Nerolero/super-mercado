package br.edu.cesar.lotetag.domain.comercial;

import java.util.List;
import java.util.Optional;

public interface PromocaoRepository {
    Promocao salvar(Promocao promocao);
    Optional<Promocao> buscarPorId(PromocaoId id);
    List<Promocao> buscarPorAlvo(TipoAlvo tipo, String referenciaId);
    List<Promocao> buscarTodas();
}
