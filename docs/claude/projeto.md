# Project: Supermercado Cooperado (EDR)

## Context
A supermarket in a cooperative. **All supply comes from the cooperative's CD** (Centro de Distribuição); no external suppliers.
Users: **Gerente** (management, rules, replenishment) and **Operador de Caixa** (PDV). The cooperative has no login: it is regulation in code (discount ceiling, ANVISA rules).
Core idea: **Motor EDR** (Event-Driven Rules) — Gatilho > Condição > Consequência, evaluated on domain events (e.g. Sell-out).

## Ubiquitous language (use these exact terms in code)
SKU (Produto, most granular catalog item) · Tag (fixed e.g. `PERECIVEL`, or custom) · Categoria · Lote (batch with validade; unit for FEFO and Recall) · FEFO · Regra EDR (Gatilho, Condição, Consequência) · Sugestão de Reposição · Requisição de Loja (to the CD) · Sell-out · Quarentena · Devolução de Cliente (B2C) · Devolução ao CD (B2B) · Teto de desconto da cooperativa.

## Bounded contexts
Catálogo · Motor EDR · Reposição (DRP) · Rastreabilidade · Comercial · Vendas (PDV) · Devoluções · Acesso (Estoque absorbed into Rastreabilidade, D24)

## MY features (Pessoa 2 — see `docs/dominio.md` §8)
| Feature | Complexity | Context | Counts for quota | Stories (summary) |
|---------|------------|---------|------------------|-------------------|
| Gerenciar Lotes | Média | Rastreabilidade | yes | cadastro de lote (validade, quantidade), saída por FEFO automática, listar lotes ativos por SKU |
| Gerenciar Produtos | Baixa | Catálogo | yes | cadastrar SKU (GTIN, descrição, NCM, CEST, unidade), validar dígito do GTIN, associar categoria e tags, editar dados fiscais/comerciais, inativar em vez de excluir |
| Controle de Inventário | Baixa | Rastreabilidade | yes | baixa por perda (motivo obrigatório), ajuste manual da quantidade de um lote |
| Painel de Reposição | Média | Reposição | extra | sugestões (saldo × giro × estoque de segurança), ajustar quantidade, gerar Requisição de Loja ao CD |
| Recebimento de Carga | Média | Rastreabilidade | extra | importar XML da NF-e do CD, conferir com GS1 (behind interfaces, P5) |
| Dashboard do Gerente | leitura | vários | no | validade próxima, itens em falta, vendas do dia |

Priority for tomorrow: the 3 quota features first, end to end (CML → .feature → domain → JPA → REST → page). Extras only after.

## Rules that must come from the user (never invent)
GTIN check-digit algorithm source, discount ceiling value, safety-stock and daily-turnover formula, "near expiry" threshold, loss reasons list.
