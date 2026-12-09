# 09/12/2026 — Claude Code: auditoria e ajustes para a apresentação (Luís)

## Pedido 1: auditoria somente leitura
Código morto, requisitos do trabalho, cota por pessoa, riscos da apresentação e roteiro de gravação.
Principais achados: só 3 dos 4 padrões; funcionalidades do William sem implementação; `spring-boot:run` falha sem
`install`; links do menu para páginas inexistentes; lote aceitava SKU inexistente.

## Pedido 2: pequenos ajustes
1. Lote só para SKU existente e ATIVO (porta `ConsultaDeSkuExistente`, INV-LOTE-18, D85), com testes de integração.
   Os testes de lote passaram a cadastrar o produto antes.
2. Menu: "Inventário" abre `lotes.html`; links de páginas inexistentes comentados.
3. README com "Como rodar".
4. Protótipo sem as entradas e páginas do modelo antigo (Compras, Fornecedores, Categorias, Tarefas).
