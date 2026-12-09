# 2026-12-08 — Claude Code: funcionalidades do Tomás

Ferramenta: Claude Code (aplicativo desktop), modelo Claude Opus. Uma sessão longa, com resumo automático de contexto no meio.

## Pedido

> Com base no documento em pdf ("Dominio Supermercado Cooperado.pdf") e usando o repositório Nerolero/super-mercado, implementar todas as
> funcionalidades de "Tomás" com base nas instruções e recomendações do pdf, em especial sem quebrar nenhuma das regras para trabalhar
> sozinho sem quebrar o trabalho dos outros (dono do contexto = dono do código; evento definido por quem publica, no `dominio-compartilhado`;
> referência a outro contexto só por identificador; implementação simples em memória enquanto o outro não terminou; termos só os da seção 4).

Também foram passados os ajustes pedidos pelo Luís (mover a Venda para `dominio-vendas` e apagar `super-dominio-vendas-pdv/`; JPA só em
`infraestrutura`; `Gtin`, `precoFinal`, `SkuId`/`LoteId` do compartilhado; Cupom; `Validate`; data como parâmetro; `.feature` de recall,
devoluções e vendas reescritos) e, no meio da sessão: "Pode continuar, mas lembra de apenas focar nas funcionalidades de (Tomás)".

## Perguntas da IA e respostas do Tomás

| Pergunta | Resposta |
|---|---|
| Prazo da devolução de cliente | 7 dias após a venda |
| Não há JDK 21 na máquina | Rodar com Java 17 (`-Djava.version=17`), sem mudar o pom |
| Login simples × Spring Security | Simples: hash PBKDF2 em Java puro; o Gerente cadastra e inativa; perfil no `sessionStorage` |

As demais decisões do Tomás (P1a, P2c, P6, P7, P9c e a confirmação das situações do lote) estão em `docs/decisoes.md` D57–D68.

## O que foi feito

- Domínio (Java puro, `Validate`, ID no construtor, evento devolvido pela entidade e postado pelo serviço):
  `dominio-vendas` (Venda, ItemVenda, Cupom, Gtin, FEFO entre lotes, `SellOutRegistrado`),
  `dominio-rastreabilidade` pacote `recall` (Recall, Tarefa de Recolhimento),
  `dominio-devolucoes` (Devolução de Cliente B2C, Devolução ao CD B2B com guia),
  `dominio-acesso` (Usuário, Perfil, Senha PBKDF2),
  `dominio-compartilhado` (`VendaId`, `UsuarioId`, eventos e enums publicados pelo Tomás).
- `.feature` (`# language: pt`) movidos para o pacote do módulo e reescritos; passos Cucumber com repositório em memória; testes JUnit das VOs.
- `aplicacao`: `XServicoAplicacao` + `XRepositorioAplicacao` + `XResumo` para Vendas, Devoluções, Recall, Acesso, Auditoria e Relatórios.
- `infraestrutura`: entidades JPA separadas + mapeamento manual, migrações Flyway V300–V303, `EventoBarramentoImpl`,
  `InfraestruturaConfiguracao` e adaptadores provisórios em memória (catálogo, lotes, auditoria).
- `apresentacao-backend`: controladores REST `backend/venda`, `backend/devolucao-de-cliente`, `backend/devolucao-ao-cd`, `backend/recall`,
  `backend/usuario`, `backend/auditoria`, `backend/relatorio`; teste de integração `FuncionalidadesDoTomasTest` (MockMvc).
- `apresentacao-frontend`: `index.html` (login), `pdv.html`, `recall.html`, `devolucoes-cliente.html`, `devolucoes-cd.html`, `perfis.html`,
  `auditoria.html`, `relatorios.html`, com `js/acesso.js` (guarda: o Caixa só acessa o PDV) e `js/formato.js`.
- Documentos: termos, regras e eventos do Tomás em `docs/dominio.md` §4; decisões em `docs/decisoes.md` e `docs/claude/decisions.md`;
  trechos do Tomás em `modelagem/lotetag.cml`.

## Verificação

- `mvnw -Djava.version=17 test` na raiz: 87 testes verdes (domínio, Cucumber, integração).
- Telas testadas no navegador com o app rodando (banco H2 em memória): login com senha errada, venda no PDV com FEFO e cupom, devolução de
  cliente, recall com quarentena, recolhimento e destruição, devolução ao CD com guia, relatórios, auditoria vazia, guarda do Caixa.
- Problema de ambiente encontrado: com JDK 17 no Windows, o Tomcat não sobe se a pasta temporária tiver caminho curto (`TOMS~1`) —
  "Unable to establish loopback connection". Solução: rodar com `-Djdk.net.unixdomain.tmpdir=C:/Users/Public`.

## Não feito / pendente

- Nada foi commitado: o Tomás revisa e faz o commit pelo GitHub Desktop.
- As implementações em memória (catálogo, lotes, auditoria) saem quando Luís e William entregarem as portas reais.

## Ajustes pedidos pelo Luís (depois de juntar a `main` com "gerenciar lotes")

- `git merge --no-commit origin/main` na branch `teste/funcionalidades-tomas`; conflitos só nos dois registros de decisões
  (ficaram as duas partes: em `docs/claude/decisions.md` as do Luís são D40–D44 e as do Tomás passaram a D45–D56).
- `JpaConfiguracao` (Luís) apagada; fica a `InfraestruturaConfiguracao` (`@AutoConfigurationPackage`).
- Beans do Recall movidos para a `RastreabilidadeConfiguracao`; `RecallControlador` foi para `apresentacao.rastreabilidade.recall`.
- `Clock` único da `ConfiguracaoGeral` injetado nas configurações de Vendas, Devoluções e Recall e no `LotesEmMemoria`.
- `modelagem/lotetag.cml` juntou sem conflito (Lote do Luís acima, Recall do Tomás abaixo).
- D60 comparada com a regra do Luís (D70): iguais para ATIVO/VENCIDO/ESGOTADO; falta combinar qual situação prevalece quando
  um lote zera por devolução ao CD (DEVOLVIDO × ESGOTADO) ou por destruição no recall (DESCARTADO × ESGOTADO).
- Decisões novas: `docs/decisoes.md` D80 e `docs/claude/decisions.md` D57.
