# Arquitetura

## Módulos

O projeto segue a arquitetura limpa, com um módulo Maven por camada e um módulo de domínio por subdomínio. A organização abaixo é a do exemplo publicado pelo professor (sgb-2025-01); o plano de trabalho previa o gerador do D5, que usa nomes parecidos (`ui-backend`, `ui-frontend`). A escolha final está em aberto (pergunta 3 ao professor).

| Módulo | Conteúdo |
|---|---|
| `pai` | Versões e plugins comuns |
| `dominio-compartilhado` | Perfis (Caixa, Gerente), exceção de domínio, interfaces de evento |
| `dominio-estoque` (principal) | Categoria, Produto, Fornecedor, Compra (com a conferência), Lote, Tarefa recorrente |
| `dominio-qualidade` (suporte) | Recall, Devolução |
| `dominio-comercial` (suporte) | Promoção, Venda |
| `aplicacao` | Serviços de aplicação e consultas (resumos) dos 3 subdomínios: o lado de leitura |
| `infraestrutura` | Entidades JPA (separadas do domínio), repositórios Spring Data, implementação dos eventos |
| `apresentacao-backend` | Controladores REST e Swagger UI |
| `apresentacao-frontend` | Angular (ou `apresentacao-vaadin`) |

## Regra de dependência

- Domínio não depende de aplicação, infraestrutura nem apresentação, e não importa Spring nem JPA.
- `dominio-qualidade` e `dominio-comercial` dependem de `dominio-estoque`; **nunca o contrário**. Por isso Compra e Fornecedor ficam em Estoque (a conferência cria lotes sem dependência entre módulos) e a Venda fica em Comercial (usa as promoções e dá baixa nos lotes de Estoque).
- Agregados se referenciam só por identificador. Entre subdomínios, guardam o identificador como texto (ex.: `loteId`).
- A entidade JPA é separada do agregado; a conversão fica na infraestrutura.

## Contratos entre pessoas

| Contrato | Oferece | Usa | Assinatura |
|---|---|---|---|
| Criar lote | Pessoa 2 (Lote) | Pessoa 1 (conferência) | `LoteId criar(numero, produtoId, compraId, fornecedorId, dataEntrega, validade, quantidade, local)` |
| Lotes comprados do produto | Pessoa 2 | Pessoa 3 (recall) | `List<LoteRecebido> consultar(produtoId)` |
| Bloquear lote / colocar em recall | Pessoa 2 | Pessoa 3 (recall), Pessoa 2 (tarefas) | `void bloquear(loteId, motivo)`, `void colocarEmRecall(loteId)` |
| Status do lote | Pessoa 2 | Pessoa 3 (promoções) | `StatusLote status(loteId)`, `boolean impedido(loteId)` |
| Itens recebidos da compra | Pessoa 1 | Pessoa 3 (devoluções) | `int quantidadeRecebida(compraId, produtoId)` |
| Registrar devolução da conferência | Pessoa 3 | Pessoa 1 (conferência) | `DevolucaoId registrarDaConferencia(compraId, produtoId, quantidade, motivo)` |
| Ordem de saída do produto | Pessoa 2 | Venda | `List<Lote> ordemDeSaida(produtoId, hoje)` |
| Baixa por venda | Pessoa 2 | Venda | `void baixarPorVenda(loteId, quantidade)` |
| Preço final | Pessoa 3 | Venda, consulta de preço | `BigDecimal precoFinal(loteId, produtoId, categoriaId, dia)` |

Cada dono publica a interface com uma implementação em memória, para os outros trabalharem antes da versão final.

## Convenções

- Uma exceção de domínio única para regra violada, com mensagem em português igual à dos arquivos `.feature`.
- Nomes de classes, métodos e campos iguais ao glossário (`docs/glossario.md`).
- A data de referência ("hoje") entra como parâmetro ou por um relógio injetado, para os cenários usarem 18/11/2026.
- Cenários BDD em português (`# language: pt`), no nível do negócio, um arquivo por funcionalidade.

## Fora do escopo

Gestão financeira, emissão fiscal (NFC-e e NF-e) e indicadores de giro: ver decisões D30 a D32 em `docs/decisoes.md`.
