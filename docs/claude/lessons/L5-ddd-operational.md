# L5 — DDD operational level: domain layer (rules + canonical code)

Every slide: "Turn off the autopilot. Make sure the code reflects the model and vice versa."

## Rules (literal from slides)
- **VO**: immutable (attributes private and final); always consistent: avoid empty constructors, validate constructor parameters.
- **Entity**: always consistent: avoid empty constructors; validate constructor parameters; validate that the object's state allows the method; validate method parameters.
- **Service**: guarantee domain consistency: validate that the domain state allows the method; validate method parameters.
- **Repository**: one interface per repository declaring its aggregate's persistence methods.

## Strategic model in CML (example `sgb.cml`)
```
Domain GereciamentoBiblioteca { Subdomain Acervo  Subdomain Administracao  Subdomain Analise }
ContextMap {
  contains Administracao  contains Acervo  contains Analise
  Acervo Shared-Kernel Administracao
  Analise Shared-Kernel Administracao
  Analise Shared-Kernel Acervo
}
BoundedContext Acervo implements Acervo { Aggregate Autor { Entity Autor { aggregateRoot  -AutorId id  String nome } } }
```

## Canonical code (from slides, flaws fixed and marked)
```java
public class Periodo {                                   // VO
    private final LocalDate inicio;
    private final LocalDate fim;
    public Periodo(LocalDate inicio, LocalDate fim) {
        notNull(inicio, "O início não pode ser nulo");
        notNull(fim, "O fim não pode ser nulo");
        isTrue(inicio.compareTo(fim) <= 0, "O início não pode ser maior que o fim");
        this.inicio = inicio; this.fim = fim;
    }
    // getters; ADD equals/hashCode (missing in slide)
}

public class Exemplar {                                  // Entity, aggregate root
    private final ExemplarId id;
    private Isbn livro;                                  // other aggregate by ID
    private Emprestimo emprestimo;                       // null = disponível
    public Exemplar(ExemplarId id, Isbn livro, Emprestimo emprestimo) {
        notNull(id, "O id não pode ser nulo");           // slide also has a ctor with id = null → D16
        this.id = id; setLivro(livro); setEmprestimo(emprestimo);
    }
    public boolean disponivel() { return emprestimo == null; }
    public EmprestimoRealizadoEvento realizarEmprestimo(SocioId tomador) {
        if (!disponivel()) throw new IllegalStateException("O exemplar não está disponível");
        var inicio = LocalDate.now();                    // → D17
        emprestimo = new Emprestimo(new Periodo(inicio, inicio.plusDays(7)), tomador);
        return new EmprestimoRealizadoEvento(this);      // returns event (Observer)
    }
    public ExemplarDevolvidoEvento devolver() {
        if (disponivel()) throw new IllegalStateException("O exemplar não está emprestado"); // slide used IllegalArgumentException (wrong for state)
        var ultimo = emprestimo; emprestimo = null;
        return new ExemplarDevolvidoEvento(this, ultimo);
    }
    // equals/hashCode by id; toString returns id
}

public interface ExemplarRepositorio {
    void salvar(Exemplar exemplar);
    Exemplar obter(ExemplarId id);                       // missing id → D19
    List<Exemplar> pesquisarDisponiveis(Isbn livro);     // replaces Livro→exemplares navigation
}

public class EmprestimoServico {                         // Domain service
    private final ExemplarRepositorio exemplarRepositorio;
    private final EventoBarramento barramento;
    public EmprestimoServico(ExemplarRepositorio r, EventoBarramento b) {
        notNull(r, "O repositório de exemplares não pode ser nulo");
        notNull(b, "O barramento de eventos não pode ser nulo");
        exemplarRepositorio = r; barramento = b;
    }
    public void realizarEmprestimo(ExemplarId exemplarId, SocioId tomador) {
        notNull(exemplarId, "O id do exemplar não pode ser nulo");  // slide validated the repository by mistake
        notNull(tomador, "O id do tomador não pode ser nulo");
        var exemplar = exemplarRepositorio.obter(exemplarId);
        var evento = exemplar.realizarEmprestimo(tomador);
        exemplarRepositorio.salvar(exemplar);
        barramento.postar(evento);
    }
    public void realizarEmprestimo(Isbn livroId, SocioId tomador) {
        notNull(livroId, "O id do livro não pode ser nulo");
        notNull(tomador, "O id do tomador não pode ser nulo");
        var disponiveis = exemplarRepositorio.pesquisarDisponiveis(livroId);
        if (disponiveis.isEmpty()) throw new IllegalArgumentException("O livro não possui exemplares disponíveis");
        realizarEmprestimo(disponiveis.get(0).getId(), tomador);
    }
}
```
Service recipe: validate parameters → load + check domain state → entity behavior → save → post event.

## BDD on the domain (example)
- In-memory `Repositorio` in `src/test/java/<base>/infraestrutura/persistencia/memoria/`: implements all repo interfaces of the context, one `HashMap` per aggregate.
- Base step class `<Contexto>Funcionalidade implements EventoBarramento`: builds `Repositorio` + all services, records posted events in `List<Object> eventos`. Feature step classes extend it.
- When steps catch rejections into `excecao` (catch ALL expected types: `IllegalArgumentException | IllegalStateException | NullPointerException`). Then steps check state (via service `obter`) AND events (count, type, payload). Message check → D18.
- Scenarios from the lesson:
```gherkin
Feature: Realizar empréstimo
  Scenario: Exemplar disponível
    Given um "exemplar" "está" disponível
    When um sócio solicita o empréstimo do exemplar
    Then o sistema realiza o empréstimo
    And o sistema notifica a realização do empréstimo
  Scenario: Exemplar indisponível
    Given um "exemplar" "não está" disponível
    When um sócio solicita o empréstimo do exemplar
    Then o sistema informa que o "exemplar" não está disponível
```
Pattern: one success + one rejection scenario per behavior; real-looking data (real ISBN, author, title).
