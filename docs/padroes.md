# Padrões de projeto

O professor pede 4 ou mais padrões entre Iterator, Decorator, Observer, Proxy, Strategy e Template Method.
Remapeamento para o modelo novo (`docs/dominio.md` seções 7 e 8). **Situação: proposta**, falta cada dono confirmar.

| Padrão | Onde | Dono | Classes | Funcionalidade |
|---|---|---|---|---|
| **Observer** | Eventos de domínio da seção 4.3 | William (observadores do Motor de Avaliação), Tomás (publica `SellOutRegistrado` e eventos de devolução) | `EventoBarramento`, `EventoObservador` (em `dominio-compartilhado`) | Motor de Avaliação, PDV, Recall |
| **Strategy** | Consequência de uma Regra EDR | William | `Consequencia` (interface), uma implementação por tipo de ação | Motor EDR |
| **Decorator** | Preço final | William | `Preco` (interface), `PrecoBase`, `PrecoComPromocao` (envolve outro `Preco`) | Promoções, PDV |
| **Iterator** | Saída FEFO | Luís | `OrdemDeSaida implements Iterable<Lote>` | Lotes, PDV |
| **Template Method** | Cálculo da sugestão de reposição | Luís | `CalculoDeSugestao` (passos fixos: saldo → giro → estoque de segurança → quantidade; um passo variável) | Painel de Reposição |

Cuidados:
- O Template Method precisa de uma classe base abstrata com o método-modelo `final`.
- O Decorator funciona por interface; `PrecoComPromocao` não herda de `PrecoBase`.
- Conta como padrão do trabalho só o que o grupo implementou, não os ganchos do framework.
