# 09/12/2026 — Claude Code: verificação das funcionalidades do William

## Pedido
Rodar `mvnw.cmd test`, subir a aplicação do zero (Flyway V200–V202 + Hibernate `validate`) e testar à mão
Gerenciar Tags, Gerenciar Promoções (Decorator) e Motor EDR / Regras (Strategy), corrigindo o que falhasse
sem mudar cenários nem valores esperados.

## O que foi feito
1. `git pull` da main (commit 624d388 do Luís). Conflito só nos registros de decisão: o Luís já tinha usado
   D85 (`docs/decisoes.md`) e D68 (`docs/claude/decisions.md`). As decisões do William foram renumeradas para
   **D86–D95** e **D69–D72**, junto com as citações no código, nas migrações e nos docs.
2. Menu (`js/layout.js`): reativados os links de Tags, Comercial/Promoções e Regras.
3. Teste: 3 exemplos de preço final falhavam (`5.49` lido como `549`). Causa: com `# language: pt` o
   `{bigdecimal}` do Cucumber usa o locale português (ponto = milhar). Correção só no glue
   (`GerenciarPromocoesFuncionalidade`): tipo de parâmetro `{decimal}` com ponto decimal. Cenários intactos.
4. `mvnw.cmd clean test`: verde, 207 testes (162 da main + 45 do William).
5. `spring-boot:run` com banco novo: Flyway aplicou V100–V303, esquema validado, consultas JPQL validadas na
   partida; nenhuma correção necessária.
6. Roteiro pela API: tag criada/editada, tag base bloqueada, tag usada por SKU não apagada, contagem de
   produtos por tag; promoção de SKU (5%) e de lote (30%), 60% recusado pelo teto; preço final 3,65 no lote
   com promoção e 5,22 no outro; PDV vendeu a 3,65; regra "Venda registrada + Tag = PERECIVEL" testada
   (dispara / não dispara), a venda gerou a notificação e a execução apareceu na Auditoria do EDR.
7. `docs/claude/requirements.md`: Strategy e Decorator preenchidos; linhas das 3 funcionalidades.

## Pendências observadas
- `modelagem/lotetag.cml` (Tags, Promoções, Regras) ainda é o desenho anterior à implementação.
- Para rodar o Maven nesta máquina é preciso `JAVA_HOME` apontando para um JDK (o PATH tem só um JRE 8).
