# Supermercado Cooperado (EDR)

Sistema para uma loja participante de uma cooperativa de supermercados. Todo o abastecimento vem do CD da cooperativa.
Usuários: Gerente e Operador de Caixa. O diferencial é o Motor EDR (Gatilho → Condição → Consequência) sobre lotes rastreados (FEFO e recall).

| Caminho | Conteúdo | Exigência do professor |
|---|---|---|
| `docs/dominio.md` | **Fonte única do domínio**: visão, subdomínios, mapa de contextos, linguagem onipresente, funcionalidades, distribuição | Descrição do domínio com linguagem onipresente |
| `modelagem/lotetag.cml` | Subdomínios, contextos, agregados e mapa de contextos | Modelo no Context Mapper |
| `dominio-*/src/test/resources/**/*.feature` | Cenários BDD em português, automatizados com Cucumber | Cenários BDD |
| `docs/padroes.md` | Padrões de projeto por funcionalidade | 4 ou mais padrões de projeto |
| `docs/arquitetura.md` | Módulos, regra de dependência, contratos entre pessoas | Arquitetura limpa |
| `docs/decisoes.md` | Registro de decisões do grupo | — |
| `docs/mapa-historias.pdf` | Mapa de histórias oficial | Mapa de histórias |
| `prototipo/` | Protótipo navegável (ainda do modelo antigo) | Protótipo de alta fidelidade |
| `ia/` | Interações com IA, com data no nome | Declaração de uso de IA |

Obsoletos (modelo antigo LoteTag): `prototipo/` e os `.feature` em `src/test/resources/features/` ainda não reescritos.

## Como rodar

Precisa do Java 21. No Windows, na raiz do projeto:

```
mvnw.cmd -q install -DskipTests
mvnw.cmd -pl apresentacao-backend spring-boot:run
```

Depois abra http://localhost:8080. O login inicial está em `apresentacao-backend/src/main/resources/acesso.properties`.
Repita o `install` depois de cada `git pull`: sem ele o `spring-boot:run` usa jars antigos dos outros módulos.
No PowerShell, escreva `.\mvnw.cmd`.

## Padrões de projeto

Detalhes e trechos em `docs/padroes.md`. Cada padrão está marcado no código com `// Pattern: <nome>`.

| Padrão | Classes | Funcionalidade | Problema que resolve |
|---|---|---|---|
| **Iterator** | `OrdemDeSaida` (`Iterable<Lote>`) e `OrdemDeSaidaIterator` (`dominio-rastreabilidade`, pacote `lote`) | Gerenciar Lotes (Luís): `GET backend/lote/ordem-de-saida`; também o PDV e o Recall, pelos adaptadores `LoteParaVendaAdaptador` e `LoteDoSkuAdaptador` | A saída FEFO (só lotes ativos, do que vence primeiro ao último; mesma validade, menor número primeiro) fica num lugar só. Quem percorre os lotes usa `for-each` e não vê a coleção nem a regra de ordenação |
| **Template Method** | `MovimentacaoDeLote` (abstrata, `aplicar(Lote)` final) e as subclasses `AjusteDeInventario`, `BaixaPorPerda`, `BaixaPorVenda`, `BaixaPorDevolucaoAoCd`, `RetornoDeCliente`, `Descarte` | Controle de Inventário (Luís); as reações a Vendas, Recall e Devoluções usam o mesmo esqueleto | Toda mudança de quantidade do lote segue os mesmos passos: valida, muda a quantidade e se registra no lote. As subclasses só definem `validar` e `novaQuantidade`, então nenhuma movimentação pula a validação ou o registro |
| **Observer** | `EventoBarramento` e `EventoObservador` (`dominio-compartilhado`), `EventoBarramentoImpl` (infraestrutura). Publicam: `VendaServico` (`SellOutRegistrado`), `RecallServico` (`RecallRegistrado`, `RecallEncerrado`), `DevolucaoDeClienteServico` (`DevolucaoDeClienteDestinada`), `DevolucaoAoCdServico` (`DevolucaoAoCdEnviada`) (Tomás). Observa: `LoteServicoAplicacao` (Luís), com `barramento.adicionar(this::tratarX)` | PDV, Gerenciar Recall, Devoluções de Cliente e ao CD (Tomás) → Gerenciar Lotes (Luís) | Vendas, Recall e Devoluções mudam o estoque sem conhecer o `Lote`: publicam um evento e a Rastreabilidade reage (baixa da venda, quarentena, descarte, devolução ao CD, retorno ao estoque). Novos interessados se inscrevem sem mudar quem publica |
| **Strategy** | `Consequencia` (interface) e as estratégias `NotificarGerente`, `SugerirPromocao`, `CriarSugestaoDeReposicao`; o contexto é o `RegraEdrServico`, que escolhe a estratégia pelo `TipoConsequencia` guardado na `RegraEdr` (`dominio-motor-edr`, pacote `regra`) | Motor EDR / Regras (William): `POST backend/regra-edr/{id}/testar` (descreve sem executar) e a cada venda, pelo observador do `SellOutRegistrado` em `RegraEdrServicoAplicacao` | Cada consequência faz uma coisa diferente quando a regra dispara. O Motor só avalia gatilho e condições e chama a estratégia, sem `if`/`switch` por tipo de ação; uma consequência nova é uma classe nova, sem mudar o Motor |
| **Decorator** | `Preco` (interface), `PrecoBase` (preço de venda do SKU) e `PrecoComPromocao` (embrulha outro `Preco` e aplica o desconto); montados pelo `PrecoServico` (`dominio-comercial`, pacote `preco`) | Gerenciar Promoções (William) → PDV (Tomás), pelo `PrecoFinalAdaptador`, que implementa `ConsultaDePrecoFinal`; também `GET backend/promocao/preco-final` | O preço final soma descontos em camadas (base → promoção do SKU → promoção do lote) sem uma classe para cada combinação; cada camada só conhece o preço que embrulha, e o PDV só vê um `Preco` |
