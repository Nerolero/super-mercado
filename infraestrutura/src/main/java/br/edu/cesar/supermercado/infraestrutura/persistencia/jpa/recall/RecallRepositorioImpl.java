package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa.recall;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallResumo;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinoFinal;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.EtapaRecall;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.OrigemRecall;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.Recall;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.RecallRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.TarefaDeRecolhimento;

interface RecallJpaRepository extends JpaRepository<RecallJpa, String> {
	List<RecallJpa> findAllByOrderByAberturaDesc();
}

@Repository
class RecallRepositorioImpl implements RecallRepositorio, RecallRepositorioAplicacao {
	@Autowired
	RecallJpaRepository repositorio;

	@Override
	public void salvar(Recall recall) {
		var jpa = new RecallJpa();
		jpa.id = recall.getId().getValor();
		jpa.origem = recall.getOrigem().name();
		jpa.sku = recall.getSku().getValor();
		jpa.motivo = recall.getMotivo();
		jpa.abertura = recall.getAbertura();
		jpa.etapa = recall.getEtapa().name();
		jpa.destinoFinal = recall.getDestinoFinal() == null ? null : recall.getDestinoFinal().name();
		jpa.encerramento = recall.getEncerramento();
		for (var tarefa : recall.getTarefas()) {
			var tarefaJpa = new TarefaDeRecolhimentoJpa();
			tarefaJpa.lote = tarefa.getLote().getValor();
			tarefaJpa.quantidadeARecolher = tarefa.getQuantidadeARecolher();
			tarefaJpa.quantidadeRecolhida = tarefa.getQuantidadeRecolhida();
			jpa.tarefas.add(tarefaJpa);
		}
		repositorio.save(jpa);
	}

	@Override
	public Optional<Recall> obter(RecallId id) {
		return repositorio.findById(id.getValor()).map(RecallRepositorioImpl::paraDominio);
	}

	@Override
	public List<RecallResumo> pesquisarResumos() {
		return repositorio.findAllByOrderByAberturaDesc().stream().map(jpa -> new RecallResumo(jpa.id, jpa.origem,
				jpa.sku, jpa.motivo, jpa.abertura, jpa.etapa, jpa.destinoFinal, jpa.encerramento,
				jpa.tarefas.stream().map(t -> new RecallResumo.Tarefa(t.lote, t.quantidadeARecolher,
						t.quantidadeRecolhida, t.quantidadeRecolhida == t.quantidadeARecolher)).toList()))
				.toList();
	}

	private static Recall paraDominio(RecallJpa jpa) {
		var tarefas = jpa.tarefas.stream().map(t -> new TarefaDeRecolhimento(new LoteId(t.lote),
				t.quantidadeARecolher, t.quantidadeRecolhida)).toList();
		var destino = jpa.destinoFinal == null ? null : DestinoFinal.valueOf(jpa.destinoFinal);
		return new Recall(new RecallId(jpa.id), OrigemRecall.valueOf(jpa.origem), new SkuId(jpa.sku), jpa.motivo,
				jpa.abertura, EtapaRecall.valueOf(jpa.etapa), tarefas, destino, jpa.encerramento);
	}
}
