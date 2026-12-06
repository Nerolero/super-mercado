# Padrões de projeto

O professor pede 4 ou mais padrões entre Iterator, Decorator, Observer, Proxy, Strategy e Template Method. O LoteTag usa quatro, com o Iterator como quinto (reserva). O Proxy foi descartado porque a persistência já usa JPA.

Os nomes de classe abaixo são os do plano de trabalho. A pasta `referencia-dominio/` traz uma implementação de referência de cada padrão (com nomes ligeiramente diferentes, indicados na última coluna), para ser levada ao projeto oficial.

| Padrão | Onde | Dono | Classes | Justificativa | Na referência |
|---|---|---|---|---|---|
| **Template Method** | Conferência de recebimento | Pessoa 1 | `ConferenciaAbstrata` (classe base com o método final `conferir`) e `ConferenciaPadrao` (subclasse final) | Os passos da conferência são sempre os mesmos (validar a compra, conferir cada item, registrar a falta, concluir); só a regra de aceitação da quantidade varia, e ela fica no método que a subclasse implementa. | `ConferenciaDeRecebimento`, `ConferenciaPadrao` |
| **Strategy** | Ação de cada tarefa recorrente | Pessoa 2 | `AcaoDeTarefa` (interface) com `RetirarDaPrateleira`, `RevisarOLote`, `AplicarDesconto` e `BloquearLote` | A tarefa recorrente guarda a ação escolhida e, quando a tarefa é marcada como feita, executa a estratégia sem `if` por tipo; uma ação nova entra sem mudar a tarefa recorrente. | `EstrategiaDeAcao`, `Acoes`, enum `Acao` |
| **Observer** | Mudança de status do lote | Pessoa 2 publica, Pessoa 3 observa | `LoteObservador` (interface em Estoque); observador em Comercial que encerra as promoções do lote bloqueado ou em recall | Quem bloqueia o lote não conhece quem reage. Estoque não depende de Comercial: a interface fica em Estoque e a implementação em Comercial (no exemplo do professor, o mesmo papel é feito por `EventoBarramento` e `EventoObservador`). | `ObservadorDeLote`, `PublicadorDeEventosDoLote`, `StatusDoLoteAlterado` |
| **Decorator** | Preço final (promoções e venda no caixa) | Pessoa 3 | `Preco` (interface), `PrecoBase` e `PrecoComPromocao` (envolve outro `Preco`) | Cada promoção aplicável embrulha o preço anterior, na ordem lote → produto → categoria. O mesmo cálculo serve à consulta de preço e ao item da venda. | `Preco`, `PrecoBase`, `DescontoPromocional`, `CalculoDePrecoFinal` |
| Iterator (reserva) | Ordem de saída FEFO | Pessoa 2 | `OrdemDeSaida implements Iterable<Lote>` com um iterador próprio | A venda e o painel percorrem os lotes do que vence primeiro para o que vence por último, sem conhecer a regra de ordenação. | `OrdemDeSaida` |

Cuidados:
- O Template Method precisa de uma classe base abstrata; as subclasses concretas podem ser `final`.
- O Decorator funciona por interface; `PrecoComPromocao` não herda de `PrecoBase`.
- Conte como padrão do trabalho só o que o grupo implementou, não os ganchos do framework.
