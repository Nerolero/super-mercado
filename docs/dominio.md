# Domínio — Supermercado Cooperado (EDR)

Documento único e oficial do domínio: visão, subdomínios, mapa de contextos, linguagem onipresente, funcionalidades e o que cada um tem que fazer.

- **Integrantes:** **William** (Pessoa 1), **Luís** (Pessoa 2) e **Tomás** (Pessoa 3). Cada um trabalha sozinho a partir daqui.
- **Pendências:** itens marcados **[a confirmar: Nome]** são decisões que **essa pessoa tem que tomar**, registrar em `docs/decisoes.md` e avisar no grupo. Lista completa por pessoa na **seção 9**.
- **Substitui** `docs/glossario.md` e a versão anterior deste arquivo (modelo antigo "LoteTag", com fornecedores e compras).
- **Fonte das funcionalidades:** PDF "Mapeamento de histórias oficial" (18 funcionalidades).

---

## 1. Visão (nível preliminar do DDD)

O sistema atende **uma loja** participante de uma **cooperativa de supermercados**.
**Todo o abastecimento vem do CD (Centro de Distribuição) da cooperativa.** A loja não compra da indústria nem de fornecedores locais: ela apenas envia **Requisições de Loja** ao CD e recebe as cargas dele.

- **Usuários:** o **Gerente** (dono da loja: catálogo, regras, lotes, reposição, promoções) e o **Operador de Caixa** (PDV).
- **A cooperativa não usa o sistema.** Ela é ambiente regulatório: o **teto de desconto** e as exigências da **ANVISA** são regras no código.
- **O diferencial é o Motor EDR** (Event-Driven Rules): o gerente cria **Regras EDR** (Gatilho → Condição → Consequência) e o sistema as avalia quando acontecem eventos de domínio (venda no caixa, validade próxima, estoque baixo).
- **O SKU é o item mais granular do catálogo. O estoque físico e a validade estão no Lote.**

Fora do escopo: compra de fornecedores externos, emissão fiscal real (NF-e/NFC-e com SEFAZ), gestão financeira (caixa, contas, conciliação).

---

## 2. Subdomínios (nível estratégico)

| Subdomínio / contexto | Tipo **[a confirmar: Luís]** | Responsabilidade |
|---|---|---|
| **Motor EDR** | Principal (core) | Regras EDR, avaliação dos eventos, disparo das consequências, histórico de execuções, simulação |
| **Rastreabilidade** | Principal (core) | Lotes, validade, ordem FEFO, quantidade por lote, quarentena, recall, ajustes de inventário |
| **Reposição** | Suporte | Sugestão de Reposição e Requisição de Loja ao CD |
| **Comercial** | Suporte | Promoções, teto da cooperativa, preço final |
| **Catálogo** | Suporte | SKUs, Categorias, Tags |
| **Devoluções** | Suporte | Devolução de Cliente (B2C) e Devolução ao CD (B2B) |
| **Vendas (PDV)** | Genérico | Frente de caixa, Venda, Sell-out |
| **Acesso** | Genérico | Login e perfis (Gerente, Caixa) |

Justificativa dos tipos: o que diferencia o produto é automatizar a loja com regras (EDR) sobre lotes rastreados (FEFO e recall). Catálogo, PDV e login existem em qualquer supermercado.
O CML atual marca 5 contextos como principais; o exemplo do professor tem um principal, um de suporte e um genérico. Reduzir para 2 principais deixa a classificação defensável.

**Estoque [a confirmar: Luís]:** o CML atual tem um contexto Estoque (`SaldoEstoque`, `Movimentacao`). Como "o estoque físico está no Lote", o saldo de um SKU é a soma das quantidades dos seus lotes. **Proposta:** absorver Estoque em Rastreabilidade, para não haver dois donos da mesma quantidade. Se o grupo mantiver Estoque, ele deve ser só leitura (saldos calculados a partir dos lotes).

---

## 3. Mapa de contextos

```mermaid
flowchart LR
  CAT["Catálogo"]
  RAS["Rastreabilidade"]
  VEN["Vendas (PDV)"]
  EDR["Motor EDR"]
  REP["Reposição"]
  COM["Comercial"]
  DEV["Devoluções"]
  ACE["Acesso"]
  CAT -->|SkuId, tags| RAS
  CAT -->|SkuId, tags| EDR
  CAT -->|SkuId| COM
  CAT -->|SkuId| REP
  RAS -->|lotes FEFO, bloqueio| VEN
  COM -->|preço final| VEN
  VEN -->|SellOutRegistrado| EDR
  VEN -->|SellOutRegistrado: baixa nos lotes| RAS
  RAS -->|ValidadeProxima, EstoqueBaixo, StatusDoLoteAlterado| EDR
  EDR -->|consequência: sugerir promoção| COM
  EDR -->|consequência: criar sugestão/requisição| REP
  RAS -->|lotes em quarentena| DEV
  VEN -->|venda original| DEV
  DEV -->|lote devolvido/baixado| RAS
```

Seta = "o de cima (upstream) fornece, o de baixo (downstream) usa". Em CML: `Upstream [U,S] -> [D,C] Downstream` (cliente-fornecedor).

**Shared Kernel** (módulo `dominio-compartilhado`, como no exemplo do professor): identificadores usados por mais de um contexto (`SkuId`, `LoteId`, `VendaId`), os eventos de domínio da tabela 4.3 e a interface `EventoBarramento` / `EventoObservador`.

Regras de dependência:
- Contextos se referenciam **só por identificador** (`SkuId`, `LoteId`), nunca pela classe do outro contexto.
- Comunicação "para trás" (de um downstream para um upstream) é feita **por evento** (Observer), nunca por chamada direta. Exemplo: Vendas não chama Rastreabilidade para dar baixa; publica `SellOutRegistrado` e Rastreabilidade reage.
- Nenhum ciclo entre módulos Maven.

---

## 4. Linguagem onipresente

Usar exatamente estes termos em telas, cenários BDD, CML e código. A coluna "No código" é o nome da classe ou do enum.

### 4.1 Termos

| Termo | No código | Contexto | Definição | Não usar |
|---|---|---|---|---|
| CD | — | todos | Centro de Distribuição da cooperativa; única origem das mercadorias e destino das devoluções B2B | fornecedor, indústria |
| Cooperativa | — | Comercial | Entidade reguladora sem login; define o teto de desconto | — |
| Gerente | `Perfil.GERENTE` | Acesso | Usuário com acesso total | administrador, dono |
| Operador de Caixa | `Perfil.CAIXA` | Acesso | Usuário restrito ao PDV | vendedor |
| Usuário | `Usuario` | Acesso | Pessoa com login, nome, perfil e senha; o Gerente cadastra, edita, inativa e reativa | conta |
| Perfil | `Perfil` (GERENTE, CAIXA) | Acesso | Define o que o usuário acessa: o Caixa só o PDV, o Gerente tudo | papel, role |
| Senha | `Senha` (VO) | Acesso | Guardada só como hash PBKDF2 com sal; ao menos 6 caracteres | — |
| SKU | `Sku` | Catálogo | Item mais granular do catálogo (ex.: Iogurte Morango 170g) | produto (aceito só em tela) |
| GTIN | `Gtin` (VO) | Catálogo | Código de barras do SKU (EAN-8/13/14), com dígito verificador | código, EAN solto |
| NCM, CEST | `Ncm`, `Cest` (VO) | Catálogo | Códigos fiscais do SKU | — |
| Unidade de medida | `UnidadeDeMedida` | Catálogo | Unidade de venda (UN, KG, L...) | — |
| Situação do SKU | `SituacaoSku` (ATIVO, INATIVO) | Catálogo | SKU inativo não é vendido nem excluído | excluir |
| Categoria | `Categoria` | Catálogo | Classificação mercadológica do SKU (ex.: Perecíveis, Limpeza) | seção |
| Tag | `Tag` | Catálogo | Rótulo semântico de SKU ou Categoria, usado pelas Regras EDR | etiqueta |
| Tag base | `Tag` com `base = true` | Catálogo | Tag do sistema (ex.: `PERECIVEL`), não pode ser editada nem apagada | tag fixa |
| Tag customizada | `Tag` com `base = false` | Catálogo | Tag criada pelo gerente (ex.: `ALTO_LUCRO`, `PROMOCAO_LOCAL`) | — |
| Lote | `Lote` | Rastreabilidade | Unidades de um SKU fabricadas juntas, com número, validade e quantidade; unidade rastreada para FEFO e recall | — |
| Validade | `validade` (`LocalDate`) | Rastreabilidade | Último dia em que o lote pode ser vendido | vencimento (aceito em tela) |
| Validade próxima | `ValidadeProxima` (evento) | Rastreabilidade | Faltam N dias ou menos para a validade **[a confirmar: Luís — N; proposta antiga: 7]** | alerta de vencimento |
| FEFO | `OrdemDeSaida` | Rastreabilidade | First Expired, First Out: a saída usa primeiro o lote de validade mais próxima | FIFO |
| Situação do lote | `SituacaoLote` (ATIVO, EM_QUARENTENA, ESGOTADO, VENCIDO, DEVOLVIDO, DESCARTADO) (Tomás confirmou as do recall e das devoluções, decisoes D60) | Rastreabilidade | Lote fora de ATIVO não é vendido | status |
| Quarentena | `SituacaoLote.EM_QUARENTENA` | Rastreabilidade | Lote em recall ou avariado, separado fisicamente e bloqueado no PDV | bloqueado |
| Recall | `Recall` | Rastreabilidade | Caso aberto por ordem da ANVISA ou do fabricante que coloca lotes em quarentena e termina com um destino final | — |
| Destino final | `DestinoFinal` (DEVOLUCAO_AO_CD, DESTRUICAO) | Rastreabilidade | O que foi feito com o lote ao encerrar o recall | — |
| Tarefa de recolhimento | `TarefaDeRecolhimento` | Rastreabilidade | Afazer do gerente para retirar o lote da prateleira | tarefa recorrente (termo antigo) |
| Origem do recall | `OrigemRecall` (ANVISA, FABRICANTE) | Rastreabilidade | Quem determinou o recall | cooperativa |
| Etapa do recall | `EtapaRecall` (EM_QUARENTENA, RECOLHENDO, ENCERRADO) | Rastreabilidade | Lotes em quarentena → recolhimento começou → encerrado com destino final | status |
| Ajuste de inventário | `AjusteDeInventario` | Rastreabilidade | Correção manual da quantidade de um lote após contagem | — |
| Baixa por perda | `BaixaPorPerda` | Rastreabilidade | Saída de unidades de um lote por avaria, quebra ou furto, com motivo | descarte |
| Motivo da perda | `MotivoPerda` (AVARIA, QUEBRA, FURTO, VENCIMENTO) **[a confirmar: Luís]** | Rastreabilidade | Justificativa obrigatória da baixa por perda | — |
| Saldo do SKU | calculado | Rastreabilidade | Soma das quantidades dos lotes ativos do SKU | estoque (como entidade) |
| Estoque mínimo / de segurança | `estoqueDeSeguranca` | Reposição | Quantidade abaixo da qual o SKU precisa de reposição | ponto de pedido (aceito) |
| Giro diário | `giroDiario` | Reposição | Média de unidades vendidas por dia, calculada a partir dos Sell-outs **[a confirmar: Luís — período]** | — |
| Sugestão de Reposição | `SugestaoDeReposicao` | Reposição | Quantidade que o sistema propõe requisitar ao CD para um SKU; o gerente pode ajustar | sugestão de compra |
| Requisição de Loja | `RequisicaoDeLoja` | Reposição | Pedido formal de abastecimento ao CD, criado pelo gerente a partir das sugestões | compra, pedido |
| Promoção | `Promocao` | Comercial | Desconto percentual sobre um SKU ou um lote, com vigência, que pode ser encerrado | oferta |
| Alvo da promoção | `AlvoPromocao` (SKU, LOTE) | Comercial | Sobre o que o desconto incide | — |
| Teto de desconto | `TetoDeDesconto` | Comercial | Percentual máximo permitido pela cooperativa **[a confirmar: William — valor]** | limite |
| Preço de venda | `precoDeVenda` (`BigDecimal`) | Comercial | Preço normal do SKU | — |
| Preço final | `Preco` (interface) | Comercial | Preço de venda após as promoções aplicáveis | preço promocional |
| Venda | `Venda` | Vendas | O que o cliente leva no caixa; tem itens, total e forma de pagamento | compra |
| Operador | `operador` (`UsuarioId`) | Vendas | Usuário que abriu a venda no caixa | caixa (como texto) |
| Situação da venda | `SituacaoVenda` (ABERTA, CONCLUIDA, CANCELADA) | Vendas | Venda concluída tem forma de pagamento e cupom; venda fechada não é cancelada | — |
| Forma de pagamento | `FormaPagamento` (DINHEIRO, CARTAO_DE_DEBITO, CARTAO_DE_CREDITO, PIX) | Vendas | Como o cliente pagou, sem integração real | — |
| Item da venda | `ItemVenda` | Vendas | SKU, lote (escolhido por FEFO), quantidade e preço final | — |
| Cupom | `Cupom` | Vendas | Comprovante da venda (sem valor fiscal nesta versão) | nota, cupom fiscal |
| Sell-out | `SellOutRegistrado` (evento) | Vendas | Fato "venda finalizada" que baixa os lotes e alimenta o Motor EDR | VendaFinalizada |
| Devolução de Cliente | `DevolucaoDeCliente` | Devoluções | Retorno ao caixa de item vendido, por defeito ou arrependimento (B2C); referencia a venda e o lote | troca |
| Destinação da devolução | `DestinacaoDevolucao` (RETORNAR_AO_ESTOQUE, AVARIA) | Devoluções | O que o gerente decide fazer com o item devolvido | — |
| Motivo da devolução | `MotivoDevolucao` (DEFEITO, ARREPENDIMENTO) | Devoluções | Por que o cliente devolveu | — |
| Prazo de devolução | `DevolucaoDeCliente.PRAZO_EM_DIAS` (7) | Devoluções | Dias após a venda em que o cliente ainda pode devolver | — |
| Devolução ao CD | `DevolucaoAoCd` | Devoluções | Retorno ao CD de lotes em quarentena ou avariados (B2B) | devolução ao fornecedor |
| Guia de Devolução | `GuiaDeDevolucao` | Devoluções | Documento que formaliza e rastreia a Devolução ao CD | — |
| Situação da devolução ao CD | `SituacaoDevolucaoAoCd` (ABERTA, ENVIADA_AO_CD, CONCLUIDA) | Devoluções | Só avança; ao enviar, gera a guia e dá baixa nos lotes | — |
| Regra EDR | `RegraEdr` | Motor EDR | Gatilho + Condição + Consequência, criada pelo gerente; pode ser ativada, editada e desativada | regra de automação, tarefa |
| Gatilho | `Gatilho` | Motor EDR | Tipo de evento que inicia a avaliação (ex.: `SellOutRegistrado`, `ValidadeProxima`, `EstoqueBaixo`) | trigger |
| Condição | `Condicao` | Motor EDR | Expressão sobre o evento e o SKU (ex.: tag = `PERECIVEL` e dias para vencer < 7) | — |
| Consequência | `Consequencia` | Motor EDR | Ação disparada quando a condição é verdadeira: `NotificarGerente`, `SugerirPromocao`, `CriarSugestaoDeReposicao`, `BloquearLote` **[a confirmar: William — lista]** | ação |
| Execução de regra | `ExecucaoDeRegra` | Motor EDR | Registro de que uma regra foi avaliada e disparou: data/hora, evento, consequência | log, alerta |
| Notificação | `Notificacao` | Motor EDR | Aviso na tela do gerente gerado por uma consequência | alerta |
| Simulação | `Simulacao` | Motor EDR | Avaliação de uma regra contra o histórico do mês anterior, sem executar consequências | — |

### 4.2 Regras de negócio já acordadas

1. Todo lote entra a partir de carga do CD.
2. A venda sai sempre pela ordem FEFO; lote vencido, em quarentena ou esgotado não é vendido.
3. Promoção com desconto acima do teto da cooperativa é rejeitada.
4. SKU não é excluído, é inativado (preserva histórico de vendas e movimentações).
5. Tag base não pode ser editada nem apagada.
6. Encerrar recall exige todas as unidades recolhidas e destino final.
7. Baixa por perda exige motivo.
8. Data de referência dos exemplos BDD: quarta, 18/11/2026.
9. Fechar a venda exige ao menos um item e a forma de pagamento; ao fechar, a venda emite o cupom e publica `SellOutRegistrado`.
10. Devolução de cliente: só de venda concluída, em até 7 dias, e até o vendido menos o já devolvido daquele lote.
11. Só lote em quarentena vai para a Devolução ao CD.
12. A loja precisa de ao menos um gerente ativo.

### 4.3 Eventos de domínio (Shared Kernel)

| Evento | Publicado por | Observado por |
|---|---|---|
| `SellOutRegistrado` | Vendas | Rastreabilidade (baixa FEFO), Motor EDR, Reposição (giro) |
| `ValidadeProxima` | Rastreabilidade | Motor EDR |
| `EstoqueBaixo` | Rastreabilidade | Motor EDR, Reposição |
| `StatusDoLoteAlterado` | Rastreabilidade | Vendas (bloqueio), Comercial (encerra promoção do lote), Motor EDR |
| `RegraDisparada` | Motor EDR | Comercial, Reposição (executam a consequência) |
| `RecallRegistrado` | Rastreabilidade (Recall, Tomás) | Rastreabilidade (lotes → EM_QUARENTENA) |
| `RecallEncerrado` | Rastreabilidade (Recall, Tomás) | Rastreabilidade (DESTRUICAO → lotes DESCARTADO) |
| `DevolucaoDeClienteDestinada` | Devoluções | Rastreabilidade (RETORNAR_AO_ESTOQUE soma ao lote) |
| `DevolucaoAoCdEnviada` | Devoluções | Rastreabilidade (baixa no lote; lote zerado → DEVOLVIDO) |

Campos dos eventos do Tomás (decisoes D61 e D62): `SellOutRegistrado` (venda, itens com SKU, lote e quantidade, data/hora); `RecallRegistrado` (nº do recall, SKU, lotes, data/hora); `RecallEncerrado` (nº do recall, lotes, destino final, data/hora); `DevolucaoDeClienteDestinada` (venda, SKU, lote, quantidade, destinação, data/hora); `DevolucaoAoCdEnviada` (guia, itens com lote e quantidade, data/hora).

---

## 5. Funcionalidades oficiais (mapa de histórias) por contexto

Requisito do professor: cada funcionalidade completa e **não apenas leitura**.

| # | Funcionalidade | Compl. | Contexto | Grava dados? | Observação |
|---|---|---|---|---|---|
| 1 | Motor EDR (Gerenciar Regras) | Média | Motor EDR | Sim | Histórias 4=5 e 7=8=9 repetidas no PDF |
| 2 | Gerenciar Tags | Baixa | Catálogo | Sim | |
| 3 | Gerenciar Produtos | Baixa | Catálogo | Sim | Depende de Categorias existirem (ver P3) |
| 4 | Gerenciar Lotes | Média | Rastreabilidade | Sim | |
| 5 | Gerenciar Recall | Baixa | Rastreabilidade | Sim | |
| 6 | Gerenciar Devoluções ao CD (B2B) | Baixa | Devoluções | Sim | |
| 7 | Painel de Reposição | Média | Reposição | Sim | |
| 8 | Gerenciar Promoções | Baixa | Comercial | Sim | |
| 9 | Consultar Relatórios | Baixa | Rastreabilidade + Vendas | **Não** | Viola "não pode ser apenas leitura" (ver P1) |
| 10 | PDV Frente de Caixa | Alta | Vendas | Sim | |
| 11 | Gerenciar Devoluções de Cliente (B2C) | Média | Devoluções | Sim | |
| 12 | Autenticação e Perfis | Baixa | Acesso | Mínimo | Login só lê credenciais (ver P1) |
| 13 | Simulador de Regras | Média | Motor EDR | Depende | Grava só se a simulação for salva (ver P1) |
| 14 | Auditoria do EDR | Baixa | Motor EDR | **Não** | Leitura (ver P1) |
| 15 | Recebimento de Carga | Média | Rastreabilidade | Sim | |
| 16 | Controle de Inventário | Baixa | Rastreabilidade | Sim | |
| 17 | Dashboard do Gerente | Média | vários | **Não** | Leitura (ver P1) |
| 18 | Motor de Avaliação Automática | Alta | Motor EDR | Sim | |

O PDF lista 18 títulos. "Gestão de Categorias" aparecia no documento de visão mas **não** está no mapa oficial.

---

## 6. Inconsistências encontradas, propostas e responsáveis

O responsável **tem que** decidir, registrar em `docs/decisoes.md` e avisar no grupo. Se não decidir, vale a proposta.

| # | Problema | Proposta | Responsável |
|---|---|---|---|
| P1a | Consultar Relatórios e Auditoria do EDR só leem dados; Autenticação quase não grava | Não contam para a cota (seção 8). Opcional: dar escrita (ex.: cadastro de usuários em Autenticação) | **Tomás** — decidido (D57) |
| P1b | Dashboard do Gerente só lê dados | Não conta para a cota (seção 8) | **Luís** |
| P1c | Simulador de Regras só grava se a simulação for salva | Salvar a simulação (regra, período, quantos disparos) | **William** |
| P2a | Sobreposições no tema da Pessoa 2: Lotes h1 (XML/GS1) = Recebimento de Carga; Produtos h4 (importar XML) idem; Lotes h4 (ajustar quantidade) = Inventário h2; Lotes h5 (alerta) = Dashboard h1 | Entrada por XML/GS1 → Recebimento de Carga; ajuste e baixa → Inventário; alerta → Dashboard + evento `ValidadeProxima`. Lotes fica com: cadastro manual, FEFO, listagem | **Luís** |
| P2b | Sobreposições no EDR: EDR h6 (histórico) = Auditoria; EDR h7 (notificação) = Motor de Avaliação; histórias 4=5 e 7=8=9 repetidas no PDF | Histórico → Auditoria (Tomás só exibe); disparo e notificação → Motor de Avaliação; corrigir o PDF | **William** |
| P2c | Sobreposições no tema da Pessoa 3: Recall h5 (devolução ao CD) e Devoluções ao CD h3 (abater estoque) | Recall só escolhe o destino final; a Devolução ao CD gera a guia e publica o evento; a baixa da quantidade é feita por Rastreabilidade (Luís) ao observar o evento | **Tomás** — decidido (D59) |
| P3 | Gerenciar Produtos associa Categoria, mas não há funcionalidade de Categorias | Categorias como lista inicial fixa (migração SQL) | **Luís** |
| P4 | Contexto Estoque duplica a quantidade dos lotes | Absorver em Rastreabilidade (seção 2) | **Luís** |
| P5 | Integrações externas (consulta ao CCG, XML da NF-e, GS1) | Validar só o dígito verificador do GTIN (regra pública GS1, sem rede); CCG, XML e GS1 atrás de interfaces com implementação simples, ou fora do escopo | **Luís** |
| P6 | Nome do evento de venda: `VendaFinalizada` (mapa) × `SellOutRegistrado` (visão/CML) | Usar `SellOutRegistrado`; Tomás define o conteúdo do evento (SKU, lote, quantidade, data) | **Tomás** — decidido (D61) |
| P7 | PDV h1 diz "itens de uma compra" | Usar "Venda" | **Tomás** — decidido (D61) |
| P8 | 5 contextos marcados como principais no CML | 2 principais (seção 2) | **Luís** |
| P9a | Valores de Rastreabilidade e Reposição: N de "validade próxima", situações do lote, motivos de perda, fórmula da sugestão (giro × estoque de segurança × período) | Preencher antes de escrever os cenários | **Luís** |
| P9b | Valores de Comercial e EDR: teto de desconto da cooperativa, lista de consequências EDR, formato da Condição | Preencher antes de escrever os cenários | **William** |
| P9c | Valores de Vendas e Devoluções: formas de pagamento, prazo para devolução de cliente, destinações da devolução | Preencher antes de escrever os cenários | **Tomás** — decidido (D63) |
| P10 | Documentos antigos ainda descrevem o LoteTag: `glossario.md`, `arquitetura.md`, `padroes.md`, `decisoes.md` (D2–D4, D25–D28), `.feature` de compras, fornecedores e tarefas-recorrentes, `referencia-dominio/` | Luís remove ou marca como obsoletos e atualiza o CML; cada um reescreve os `.feature` das suas funcionalidades | **Luís** (limpeza e CML), **cada um** (seus `.feature`) |
| P11 | Grupo com 3 integrantes; o requisito pede 4 a 6 | Confirmar com o professor | **Luís** |

## 7. Padrões de projeto no modelo novo (proposta)

O `docs/padroes.md` amarra os padrões a funcionalidades que não existem mais. Remapeamento natural:

| Padrão | Onde | Funcionalidade |
|---|---|---|
| Observer | `EventoBarramento` + observadores dos eventos da seção 4.3 | Motor de Avaliação, PDV, Recall |
| Strategy | `Consequencia` (interface) com uma implementação por tipo de ação | Motor EDR |
| Decorator | `Preco` → `PrecoBase`, `PrecoComPromocao` | Promoções, PDV |
| Iterator | `OrdemDeSaida implements Iterable<Lote>` (FEFO) | Lotes, PDV |
| Template Method | `CalculoDeSugestao` (passos fixos: saldo → giro → estoque de segurança → quantidade; um passo variável) ou importação de carga (XML × GS1) | Reposição ou Recebimento de Carga |

---

## 8. Distribuição das funcionalidades

Regra do professor, por integrante: **2 altas**, ou **1 média + 2 baixas**, ou **4 baixas**; cada uma completa e **não apenas leitura**.
"Cota" = o que atende essa regra (só funcionalidades que gravam dados). "Também" = o restante do tema, dividido para equilibrar os pontos do grupo.

| Pessoa | Tema | Cota (regra do professor) | Também | Pontos |
|---|---|---|---|---|
| 1 — **William** | Automação (EDR) | Motor EDR / Regras (M, 8) + Gerenciar Tags (B, 3) + Gerenciar Promoções (B, 4) | Motor de Avaliação Automática (A, 13), Simulador de Regras (M, 5) | 33 |
| 2 — **Luís** | Catálogo e Estoque | Gerenciar Lotes (M, 8) + Gerenciar Produtos (B, 8) + Controle de Inventário (B, 3) | Painel de Reposição (M, 5), Recebimento de Carga (M, 5), Dashboard do Gerente (leitura, 3) | 32 |
| 3 — **Tomás** | Loja, Recall e Devoluções | Devoluções de Cliente B2C (M, 5) + Gerenciar Recall (B, 5) + Devoluções ao CD (B, 3) | PDV Frente de Caixa (A, 8), Autenticação e Perfis (B, 5), Auditoria do EDR (leitura, 2), Relatórios (leitura, 2) | 30 |

Mudanças em relação à divisão anterior (31 / 33 / 31):
- **Promoções: Luís → William.** William não tinha uma segunda baixa que gravasse dados (Auditoria é só leitura). Promoções encaixa no tema: a consequência `SugerirPromocao` do EDR cria promoções.
- **Auditoria do EDR: William → Tomás**, que já cuida das telas de leitura (Relatórios).
- **Dashboard: Tomás → Luís.** Os dados do dashboard (validade próxima, itens em falta) são de Rastreabilidade e Reposição.
- Cotas de todos ficam em "1 média + 2 baixas" que gravam dados, sem depender de interpretação.
- Relatórios, Auditoria e Dashboard não contam para a cota de ninguém (P1).

**[a confirmar: Luís]** O requisito pede grupos de **4 a 6** integrantes; o grupo tem 3. Confirmar com o professor se o grupo foi autorizado.

Padrões de projeto por pessoa (seção 7): **William** → Strategy (`Consequencia`), Decorator (`Preco`), Observer (observadores do Motor de Avaliação); **Luís** → Iterator (`OrdemDeSaida` FEFO), Template Method (`CalculoDeSugestao`); **Tomás** → Observer (publica `SellOutRegistrado` e eventos de devolução).

---

## 9. O que cada um tem que fazer

Regras para trabalhar sozinho sem quebrar o trabalho dos outros:
- **Dono do contexto = dono do código e do trecho do CML** daquele contexto. Ninguém altera o contexto de outro; pede no grupo.
- **Quem publica um evento define o evento** (nome e campos) no `dominio-compartilhado` e avisa no grupo antes de mudar.
- Referência a outro contexto só por identificador (`SkuId`, `LoteId`, `VendaId`). `SkuId` e `LoteId` são do Luís; `VendaId` é do Tomás; `RegraEdrId` é do William.
- Enquanto o outro não terminou, use uma implementação simples (em memória) da interface dele; a versão real entra depois.
- Termos: só os da seção 4. Termo novo entra primeiro neste documento.

### William — Automação (EDR)
Funcionalidades: Motor EDR / Regras, Gerenciar Tags, Gerenciar Promoções (cota); Motor de Avaliação Automática, Simulador de Regras.
Contextos: Motor EDR; Comercial; Tags dentro de Catálogo (combinar com Luís o pacote).
Tem que decidir: **P1c, P2b, P9b**; tipo de Condição (texto livre × campos fixos); lista final de Consequências.
Depende de: eventos `SellOutRegistrado` (Tomás), `ValidadeProxima`, `EstoqueBaixo`, `StatusDoLoteAlterado` (Luís).
Entrega aos outros: `Preco` final para o PDV (Tomás); consequência que cria Sugestão de Reposição (Luís).

### Luís — Catálogo e Estoque
Funcionalidades: Gerenciar Lotes, Gerenciar Produtos, Controle de Inventário (cota); Painel de Reposição, Recebimento de Carga, Dashboard.
Contextos: Catálogo (SKU, Categoria), Rastreabilidade (Lote, FEFO, inventário), Reposição.
Tem que decidir: **P1b, P2a, P3, P4, P5, P8, P9a, P10, P11**; tipos dos subdomínios; destino do contexto Estoque.
Depende de: `SellOutRegistrado` (Tomás) para dar baixa FEFO e calcular o giro; recall e devolução ao CD (Tomás) para mudar a situação do lote.
Entrega aos outros: `SkuId`, tags do SKU, `OrdemDeSaida` FEFO e bloqueio de lote para o PDV; eventos `ValidadeProxima`, `EstoqueBaixo`, `StatusDoLoteAlterado`; o CML atualizado e a limpeza dos documentos antigos.

### Tomás — Loja, Recall e Devoluções
Funcionalidades: Devoluções de Cliente B2C, Gerenciar Recall, Devoluções ao CD (cota); PDV, Autenticação e Perfis, Auditoria do EDR, Relatórios.
Contextos: Vendas (PDV), Devoluções, Acesso; Recall dentro de Rastreabilidade (combinar com Luís o pacote e quem muda a situação do lote).
Decidido em 08/12/2026: P1a (D57), login simples (D58), P2c (D59), situações do lote (D60), P6 e P7 (D61), P9c (D63).
Depende de: `OrdemDeSaida` e situação do lote (Luís); `Preco` final (William); histórico de execuções do EDR (William) para a Auditoria.
Entrega aos outros: evento `SellOutRegistrado`; eventos de recall e de devolução; `VendaId`.
