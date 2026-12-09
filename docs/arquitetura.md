# Arquitetura

Fonte do domínio: `docs/dominio.md` (contextos na seção 2, mapa na seção 3, eventos na seção 4.3).
Organização igual à do exemplo do professor (sgb-2025-01): arquitetura limpa, um módulo Maven por camada e um módulo de domínio por contexto delimitado.

## Módulos

| Módulo | Conteúdo | Dono |
|---|---|---|
| `pai` | Versões e plugins comuns | Luís |
| `dominio-compartilhado` | Shared Kernel: `SkuId`, `LoteId`, `VendaId`, eventos da seção 4.3, `EventoBarramento` / `EventoObservador` | quem publica o evento define o evento |
| `dominio-catalogo` | SKU, Categoria, Tag | Luís (Tags: William) |
| `dominio-rastreabilidade` | Lote, FEFO (`OrdemDeSaida`), Ajuste de inventário, Baixa por perda, Recall | Luís (Recall: Tomás) |
| `dominio-reposicao` | Sugestão de Reposição, Requisição de Loja (não implementado nesta entrega; módulo vazio) | Luís |
| `dominio-comercial` | Promoção, Teto de desconto, Preço final | William |
| `dominio-motor-edr` | Regra EDR, Execução de regra, Notificação (Simulação não implementada nesta entrega) | William |
| `dominio-vendas` | Venda, Item da venda, Cupom | Tomás |
| `dominio-devolucoes` | Devolução de Cliente, Devolução ao CD, Guia de Devolução | Tomás |
| `dominio-acesso` | Usuário, Perfil (Gerente, Caixa) | Tomás |
| `aplicacao` | Serviços de aplicação e consultas (resumos): lado de leitura | cada um, do seu contexto |
| `infraestrutura` | Entidades JPA (separadas do domínio), repositórios Spring Data, implementação do `EventoBarramento`, migrações Flyway | cada um, do seu contexto |
| `apresentacao-backend` | Controladores REST e Swagger UI | cada um, do seu contexto |
| `apresentacao-frontend` | Páginas HTML/CSS/JS servidas pelo Spring Boot | cada um, do seu contexto |

## Regra de dependência

- Apresentação e infraestrutura → aplicação → domínio. O domínio não importa Spring, JPA nem web.
- Todo `dominio-<contexto>` depende só de `dominio-compartilhado`. Nenhum ciclo entre módulos.
- Contextos se referenciam **só por identificador** (`SkuId`, `LoteId`, `VendaId`), nunca pela classe do outro contexto.
- Comunicação de um downstream para um upstream é feita **por evento** (Observer), nunca por chamada direta. Ex.: Vendas não chama Rastreabilidade para dar baixa; publica `SellOutRegistrado` e Rastreabilidade reage.
- A entidade JPA é separada do agregado; a conversão fica na infraestrutura.

## Contratos entre pessoas

| Contrato | Oferece | Usa |
|---|---|---|
| `SkuId`, tags do SKU | Luís (Catálogo) | William (EDR, Comercial), Tomás |
| `OrdemDeSaida` FEFO e situação do lote | Luís (Rastreabilidade) | Tomás (PDV) |
| Eventos `ValidadeProxima`, `EstoqueBaixo`, `StatusDoLoteAlterado` (não implementados nesta entrega; D94) | Luís | William (Motor EDR), Tomás (Vendas), William (Comercial) |
| Evento `SellOutRegistrado` e `VendaId` | Tomás (Vendas) | Luís (baixa FEFO, giro), William (Motor EDR) |
| Eventos de recall e de devolução | Tomás | Luís (muda a situação e a quantidade do lote) |
| `Preco` final | William (Comercial) | Tomás (PDV) |
| Evento `RegraDisparada` (consequências) (não implementado: o disparo grava `ExecucaoDeRegra` e `Notificacao`, D93–D94) | William (Motor EDR) | William (Comercial), Luís (Reposição) |

Enquanto o dono não termina, os outros usam uma implementação simples (em memória) da interface.

## Convenções

- Nomes de classes, métodos e campos iguais à seção 4 de `docs/dominio.md`. Termo novo entra primeiro lá.
- Validação com `org.apache.commons.lang3.Validate`, mensagens em português iguais às dos arquivos `.feature`.
- Cenários BDD em português (`# language: pt`), um arquivo por funcionalidade. Data de referência: quarta, 18/11/2026.

## Fora do escopo

Compra de fornecedores externos, emissão fiscal real (NF-e/NFC-e com SEFAZ), gestão financeira (`docs/dominio.md` seção 1).
