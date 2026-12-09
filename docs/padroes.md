# Padrões de projeto

O professor pede 4 ou mais padrões entre Iterator, Decorator, Observer, Proxy, Strategy e Template Method.
Esta página descreve o que **está implementado** (mesma tabela do `README.md`). Cada padrão está marcado no código com
`// Pattern: <nome>`. Conta como padrão do trabalho só o que o grupo implementou, não os ganchos do framework.

| Padrão | Situação | Dono | Funcionalidade |
|---|---|---|---|
| Iterator | Implementado | Luís | Gerenciar Lotes (e PDV, Recall pelos adaptadores) |
| Template Method | Implementado | Luís | Controle de Inventário (e reações a Vendas, Recall e Devoluções) |
| Observer | Implementado | Tomás publica, Luís observa | PDV, Recall, Devoluções → Gerenciar Lotes |
| Strategy | A fazer | William | Motor EDR |
| Decorator | A fazer | William | Gerenciar Promoções, PDV |

## Iterator — ordem de saída FEFO (Luís)

- **Classes:** `OrdemDeSaida implements Iterable<Lote>` e `OrdemDeSaidaIterator implements Iterator<Lote>`
  (`dominio-rastreabilidade`, pacote `lote`). Quem cria: `LoteServico.ordemDeSaida(sku)`.
- **Funcionalidade:** Gerenciar Lotes, consulta `GET backend/lote/ordem-de-saida?sku=...`
  (`LoteServicoAplicacao.pesquisarOrdemDeSaida`). Também usada pelo PDV (`LoteParaVendaAdaptador`) e pela escolha dos
  lotes do recall (`LoteDoSkuAdaptador`).
- **Problema que resolve:** a regra FEFO (só lotes disponíveis para venda, do que vence primeiro ao que vence por
  último; mesma validade, menor número primeiro; INV-LOTE-2) fica num lugar só. A `OrdemDeSaida` guarda os lotes num
  array interno, e o cliente só percorre com `for-each`, sem ver a coleção nem a ordenação. Se a regra mudar, muda só
  a `OrdemDeSaida`.

```java
for (var lote : loteServico.ordemDeSaida(sku)) {   // Iterator
    lotes.add(new LoteParaVenda(lote.getId(), lote.getValidade(), lote.getQuantidade(), true));
}
```

## Template Method — movimentações do lote (Luís)

- **Classes:** `MovimentacaoDeLote` (abstrata e `sealed`; `aplicar(Lote)` é `final`) e as subclasses
  `AjusteDeInventario`, `BaixaPorPerda` (Controle de Inventário), `BaixaPorVenda`, `BaixaPorDevolucaoAoCd`,
  `RetornoDeCliente` e `Descarte` (reações a Vendas, Recall e Devoluções) (`dominio-rastreabilidade`, pacote `lote`).
- **Funcionalidade:** Controle de Inventário (`POST backend/lote/{id}/ajustar-quantidade` e `{id}/baixar-por-perda`).
  As reações aos eventos usam o mesmo esqueleto, e todas aparecem no histórico do lote
  (`GET backend/lote/{id}/movimentacoes`).
- **Problema que resolve:** toda mudança de quantidade do lote segue os mesmos passos, na mesma ordem: valida, calcula
  a nova quantidade e se registra no lote (INV-LOTE-12). O método-modelo `aplicar` é `final`; as subclasses só definem
  os passos que variam, `validar` e `novaQuantidade`. As saídas (perda, venda, devolução ao CD) reaproveitam o passo
  comum `validarSaida` (INV-LOTE-5 e 10). Nenhuma movimentação consegue pular a validação ou o registro.

```java
public final void aplicar(Lote lote) {      // Template Method
    validar(lote);                          // varia
    lote.alterarQuantidade(this, novaQuantidade(lote));   // varia + passo fixo
}
```

## Observer — eventos de domínio entre contextos (grupo)

- **Sujeito e observador:** `EventoBarramento` (`adicionar`, `postar`) e `EventoObservador<E>` em
  `dominio-compartilhado`; implementação síncrona `EventoBarramentoImpl` (infraestrutura, sobre os eventos do Spring).
- **Publicadores (Tomás):** `VendaServico` (`SellOutRegistrado`, ao fechar a venda), `RecallServico`
  (`RecallRegistrado`, `RecallEncerrado`), `DevolucaoDeClienteServico` (`DevolucaoDeClienteDestinada`) e
  `DevolucaoAoCdServico` (`DevolucaoAoCdEnviada`).
- **Observador (Luís):** `LoteServicoAplicacao` se inscreve no construtor com `barramento.adicionar(this::tratarX)`:

| Evento | Reação do Lote (D60) |
|---|---|
| `SellOutRegistrado` | `darBaixa` de cada item no lote vendido (`BaixaPorVenda`) |
| `RecallRegistrado` | `colocarEmQuarentena` dos lotes do recall (saem da venda) |
| `RecallEncerrado` | `DESTRUICAO` → `descartar` (quantidade 0, `DESCARTADO`); `DEVOLUCAO_AO_CD` → continua em quarentena |
| `DevolucaoAoCdEnviada` | `devolverAoCd` das quantidades enviadas; ao zerar, `DEVOLVIDO` |
| `DevolucaoDeClienteDestinada` | `RETORNAR_AO_ESTOQUE` → `retornarAoEstoque`; `AVARIA` não muda o lote |

- **Problema que resolve:** Vendas, Recall e Devoluções mudam o estoque sem conhecer o `Lote` (contextos separados,
  referência só por `LoteId`). Quem publica não sabe quem observa; novos interessados (por exemplo, o Motor de
  Avaliação do William, que vai observar `SellOutRegistrado`) se inscrevem sem mudar o publicador.
- **Transação:** o barramento é síncrono, então o tratador roda na transação do comando que publicou
  (`@Transactional` do Spring em `VendaServicoAplicacao`, `RecallServicoAplicacao` e `DevolucoesServicoAplicacao`).
  A venda e a baixa no lote são gravadas juntas ou nenhuma das duas (D83).

## Strategy — consequência da regra EDR (William, a fazer)

_Previsto: `Consequencia` (interface), uma implementação por tipo de ação do Motor EDR._

## Decorator — preço final (William, a fazer)

_Previsto: `Preco` (interface), `PrecoBase`, `PrecoComPromocao` (envolve outro `Preco`). Vai substituir o
`PrecoFinalProvisorio` (infraestrutura), que hoje implementa a porta `ConsultaDePrecoFinal` do PDV com o preço de
venda do SKU._
