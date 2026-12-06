# Glossário — linguagem onipresente do Supermercado Cooperativa

Todo nome usado no CML, no código, nos arquivos `.feature` e nas telas sai desta tabela. Se um termo mudar durante a programação, ele muda aqui primeiro (responsável: Pessoa 2).

Convenção de código: classes de domínio em português, iguais ao termo (ex.: `Sku`, `Lote`, `RegraEdr`); termos técnicos de infraestrutura em inglês (`Repository`, `Controller`).

Data de referência dos exemplos: **quarta, 18/11/2026** (a mesma do protótipo).

## Geral

| Termo | Definição | Não usar | Exemplo | Contexto |
|---|---|---|---|---|
| Gerente / Dono da Loja | Usuário responsável pela gestão da loja: cadastro de regras EDR, validação de sugestões de reposição, recalls, devoluções e promoções. Também pode vender no PDV. | Administrador, gestor | "O gerente aprovou a requisição de loja." | Compartilhado |
| Operador de Caixa | Usuário de frente de caixa (PDV): registra sell-outs, consulta preço, cancela item antes de fechar. Não acessa regras, reposição nem recall. | Caixa, operador, atendente | "O operador de caixa fechou a venda V-0001." | Compartilhado |
| Perfil | Papel do usuário no login: Gerente ou Operador de Caixa. Decide o que cada um vê e pode fazer. | Permissão, nível | "Entrou com perfil Gerente." | Compartilhado |
| Cooperativa | Ambiente regulatório da loja. Não é um usuário logado. Define regras de negócio no código (ex: teto máximo de desconto de 90%, regras sanitárias ANVISA). A loja compra dos CDs da cooperativa. | Fornecedor, gestor da cooperativa | "A cooperativa estabelece o limite de desconto." | Compartilhado |
| CD (Centro de Distribuição) | Centro de distribuição da cooperativa de quem a loja compra. Identificado por CNPJ único. | Fornecedor, armazém | "CD Recife, CNPJ 12.345.678/0001-90." | Compartilhado |
| Notificação | Aviso do sistema ao gerente sobre algo que pede atenção. Pode ser lida ou arquivada. Não é uma tarefa EDR. | Alerta | "Notificação: lote L2311-045 perto do vencimento." | Compartilhado |

## Estoque — compras e fornecedores

| Termo | Definição | Não usar | Exemplo | Contexto |
|---|---|---|---|---|
| Cooperativa | Rede de mercados associados que compram juntos. Cada loja compra dos centros de distribuição (CDs) da cooperativa, e os CDs compram direto da indústria. | Franquia, matriz | "A loja é associada à cooperativa." | Estoque |
| Fornecedor | Centro de distribuição (CD) da cooperativa de quem a loja compra. A rede pode ter mais de um CD. Identificado por CNPJ único. | Indústria, fabricante, parceiro | "CD Recife, CNPJ 12.345.678/0001-90." | Estoque |
| Compra | Pedido de mercadoria feito pelo gerente a um CD da cooperativa, com itens, quantidades, custo e entrega prevista. "Compra" é nome provisório, a confirmar com o professor. | Remessa, pedido, lote, venda | "A compra C-006 do CD Caruaru chega em 20/11." | Estoque |
| Item da compra | Linha da compra: um produto, a quantidade prevista e o custo unitário. A quantidade deve ser maior que zero. | — | "100 un de Arroz Branco 5kg a R$ 21,60." | Estoque |
| Entrega prevista | Data e hora em que a compra deve chegar. | Agendamento, doca | "Entrega prevista: 18/11/2026 09:00." | Estoque |
| Situação da compra | Pendente, Recebida ou Cancelada. Só avança: Pendente → Recebida ou Pendente → Cancelada. | Status do pedido | "C-007 está Cancelada." | Estoque |
| Conferência de recebimento | Verificação, item por item, do que chegou de uma compra pendente. Ao ser concluída, cria os lotes dos itens aceitos e passa a compra a Recebida. | Checagem, entrada | "A conferência da C-005 criou 2 lotes." | Estoque |
| Estado do item conferido | OK, Divergência, Avariado ou Recusado. | — | "Queijo Prato 500g: Avariado." | Estoque |
| Divergência | Item aceito que chegou em quantidade menor que a prevista. A falta fica registrada na compra e não gera devolução, porque não foi recebida. | Falta (como estado) | "Faltaram 4 un de Queijo Mussarela 500g." | Estoque |
| Item avariado | Item que chegou danificado. Não vira lote e gera devolução. | Quebra | "20 un de Queijo Prato 500g avariadas." | Estoque |
| Item recusado | Item que o gerente não aceitou por outro motivo (fora do pedido, sem nota etc.). Não vira lote e gera devolução. | Rejeitado | "40 un de Queijo Mussarela 500g recusadas." | Estoque |

## Estoque — produtos, lotes e tarefas

| Termo | Definição | Não usar | Exemplo | Contexto |
|---|---|---|---|---|
| Fabricante | Indústria que produz o produto e numera os lotes. É informado no produto e pode originar um recall. A loja não compra direto dele. | Fornecedor | "Fabricante: Laticínios Boa Vista." | Estoque |
| Produto | Mercadoria vendida pela loja, com fabricante, código de barras único, preço de venda maior que zero, uma categoria e um estoque mínimo. Pode ser inativado, mas não excluído se tiver lotes. | Item (sozinho), mercadoria, SKU | "Leite Integral 1L, R$ 5,49." | Estoque |
| Categoria | Grupo de produtos. Cada produto pertence a uma só categoria. Substitui as antigas "tags". | Tag, etiqueta, grupo | "Laticínios." | Estoque |
| Estoque mínimo | Quantidade abaixo da qual o produto fica em falta. Não pode ser negativo. | Ponto de pedido | "Mínimo do Arroz Branco 5kg: 50." | Estoque |
| Estoque disponível | Soma das quantidades dos lotes ativos e perto do vencimento de um produto. Lotes vencidos, bloqueados, em recall ou esgotados não entram. | Saldo, estoque total | "Iogurte: 0 disponível (72 em recall)." | Estoque |
| Item em falta | Produto ativo cujo estoque disponível é menor que o estoque mínimo. | Ruptura | "Arroz Branco 5kg está em falta (18 de 50)." | Estoque |
| Lote | Conjunto de unidades de um produto recebidas numa compra, identificado pelo número do fabricante e com a mesma validade. Só nasce da conferência de uma compra. O número é único por produto e fornecedor. | Remessa, partida, compra | "Lote L2311-045 do Leite Integral 1L, validade 21/11/2026." | Estoque |
| Validade | Último dia em que as unidades do lote podem ser vendidas. | Vencimento (como data) | "Validade 21/11/2026." | Estoque |
| Dias restantes | Dias entre a data de referência e a validade. Negativo quando vencido. | — | "3 dias." | Estoque |
| Status do lote | Ativo, Perto do vencimento, Vencido, Bloqueado, Em recall ou Esgotado. Em recall e Bloqueado prevalecem sobre os status por validade. | Situação do lote | "L2311-051: Em recall." | Estoque |
| Perto do vencimento | Status do lote quando faltam 7 dias ou menos para a validade. | Vencendo, crítico | "L2310-112 ficou perto do vencimento em 18/11." | Estoque |
| Esgotado | Status do lote com quantidade zero. | Zerado | "L2310-033 está esgotado." | Estoque |
| Ordem de saída (FEFO) | Ordem em que os lotes devem sair: o que vence primeiro sai primeiro. Lotes vencidos, bloqueados, em recall ou esgotados ficam fora da ordem. | FIFO, PEPS | "L2311-045 é o 1º da ordem de saída." | Estoque |
| Local | Onde as unidades de um lote estão guardadas: Área de vendas, Depósito ou Câmara fria. A soma dos locais é igual à quantidade do lote. | Doca, endereço | "Câmara fria: 48 un." | Estoque |
| Bloqueio | Ação do gerente que tira o lote da ordem de saída, das promoções e da geração de tarefas, com um motivo. Lote bloqueado não pode ser editado. | Trava, suspensão | "Lote bloqueado: embalagem danificada." | Estoque |
| Descarte | Retirada definitiva de unidades de um lote, com motivo (Vencido ou Avariado). Não pode passar da quantidade do lote. | Baixa, perda | "Descarte de 50 un do L2310-033 (vencido)." | Estoque |
| Tarefa recorrente | Regra que, para uma categoria, gera uma tarefa para cada lote quando faltam N dias para a validade. Pode ser ligada ou desligada. | Rotina, regra por tag | "Retirar laticínios da prateleira 1 dia antes." | Estoque |
| Gatilho | Número de dias antes da validade em que a tarefa recorrente gera a tarefa. Zero significa "no dia da validade". | Prazo (no sentido de regra) | "Gatilho: 3 dias antes." | Estoque |
| Ação | O que a tarefa manda fazer: Retirar da prateleira, Revisar o lote, Aplicar desconto (%) ou Bloquear lote. | Comando | "Ação: Aplicar desconto de 30%." | Estoque |
| Tarefa | Ocorrência gerada por uma tarefa recorrente para um lote, com prazo no dia do gatilho. O gerente a marca como feita, e então a ação é executada. Cada lote recebe no máximo uma tarefa de cada tarefa recorrente. | Alerta, lembrete | "Revisar o lote L2310-112 até 18/11." | Estoque |
| Situação da tarefa | A fazer, Feita ou Atrasada (a fazer com prazo vencido). | — | "Retirar o L2310-900: Atrasada." | Estoque |

## Qualidade

| Termo | Definição | Não usar | Exemplo | Contexto |
|---|---|---|---|---|
| Recall | Recolhimento de lotes de um produto determinado por um comunicado da Anvisa, do fabricante ou da cooperativa. O número do comunicado é único. | Alerta Anvisa, aviso | "Recall RC-2026-0412 do Iogurte de Morango 170g." | Qualidade |
| Comunicado | Documento que origina o recall, com número, origem (Anvisa, Fabricante ou Cooperativa), tipo (Voluntário ou Determinado), motivo e gravidade. | Alerta | "Comunicado RC-2026-0412, gravidade alta." | Qualidade |
| Lotes comprados do produto | Todos os lotes de um produto recebidos em compras, inclusive esgotados. É a lista de onde o gerente escolhe os lotes afetados. | Lotes em estoque | "L2311-051 (72 un) e L2310-033 (esgotado)." | Qualidade |
| Etapa do recall | Registrado, Bloqueado, Recolhendo ou Encerrado. Só avança. | Status do recall | "RC-2026-0412: Recolhendo." | Qualidade |
| Recolhimento | Registro das unidades recolhidas em cada local. O recolhido nunca passa do a recolher. | Coleta | "Câmara fria: 34 de 48." | Qualidade |
| Destino final | O que se faz com as unidades recolhidas: Devolução ao fornecedor ou Descarte. Obrigatório para encerrar. | — | "Destino: devolução ao fornecedor." | Qualidade |
| Devolução | Envio de unidades de volta ao CD (fornecedor), ligado a uma compra. A quantidade não passa do recebido menos o já devolvido. | Estorno, troca | "DV-007: 40 un de Queijo Mussarela 500g." | Qualidade |
| Motivo da devolução | Avariado, Vencido, Recall, Recusado na conferência ou Outro. Obrigatório. | — | "Motivo: Avariado." | Qualidade |
| Situação da devolução | Aberta, Enviada ao fornecedor ou Concluída. Só avança. | Status | "DV-006: Enviada ao fornecedor." | Qualidade |

## Comercial — promoções

| Termo | Definição | Não usar | Exemplo | Contexto |
|---|---|---|---|---|
| Promoção | Desconto de 1% a 90% sobre um alvo, durante uma vigência. Lotes vencidos, bloqueados ou em recall ficam fora. Um lote não pode ter duas promoções de lote ativas. | Oferta, liquidação | "Validade Leite Integral: 30%." | Comercial |
| Alvo | Aquilo a que a promoção se aplica: uma Categoria, um Produto ou um Lote. | Escopo | "Alvo: Lote L2311-045." | Comercial |
| Vigência | Período de início e fim da promoção. O fim deve ser depois do início. | Validade (da promoção) | "18–19/11." | Comercial |
| Origem da promoção | Manual (criada pelo gerente) ou Tarefa recorrente (criada ao concluir uma tarefa de desconto). Promoção de tarefa recorrente vale do gatilho até a véspera da retirada da prateleira. | Automática | "Origem: Tarefa recorrente." | Comercial |
| Status da promoção | Agendada, Ativa, Encerrada ou Cancelada. Só avança. | — | "Semana do Arroz: Agendada." | Comercial |
| Preço final | Preço de venda depois dos descontos acumulados em sequência: lote → produto → categoria (regra proposta, a confirmar). | Preço promocional | "Leite L2311-045: R$ 5,49 → R$ 3,65." | Comercial |

## Comercial — vendas

Atenção: **Compra** é o que o mercado compra do fornecedor; o que o cliente leva no caixa é **Venda**. Nunca usar "compra" para a venda ao cliente.

| Termo | Definição | Não usar | Exemplo | Contexto |
|---|---|---|---|---|
| Venda | Registro do que um cliente leva no caixa: itens, total e forma de pagamento. Aberta enquanto o caixa lê os produtos; Concluída quando é fechada, e então não volta atrás. | Compra, pedido, cupom | "Venda V-0001: 3 itens, R$ 18,35, Pix." | Comercial |
| Item da venda | Produto vendido, com quantidade, lote de onde saiu e preço cobrado (o preço final daquele lote). Se a quantidade sair de dois lotes, o item vira uma linha por lote. | Produto vendido | "2 × Leite Integral 1L (L2311-045) a R$ 3,65." | Comercial |
| Baixa por venda | Saída das unidades vendidas dos lotes, na ordem de saída FEFO. Lote vencido, bloqueado, em recall ou esgotado não é vendido. Se o estoque disponível não basta, o item é recusado. | Débito de estoque | "A venda baixou 2 un do L2311-045." | Comercial (usa Estoque) |
| Cancelar item | Retirar um item da venda aberta, antes de fechar. As unidades não chegam a sair do lote. | Estorno | "O caixa cancelou o item Arroz Branco 5kg." | Comercial |
| Fechar a venda | Concluir a venda com a forma de pagamento. É neste momento que acontece a baixa por venda. Uma venda fechada não é cancelada nesta versão. | Finalizar compra | "Venda fechada no cartão de débito." | Comercial |
| Forma de pagamento | Dinheiro, Cartão de débito, Cartão de crédito ou Pix. Só é registrada: não há integração com maquininha ou banco. | Meio de pagamento | "Forma de pagamento: Pix." | Comercial |
| Consulta de preço | Ver o preço final de um produto pelo código de barras, sem vender. | Verificador | "Consulta: Leite Integral 1L, R$ 3,65." | Comercial |

## Termos aposentados (versão antiga do protótipo)

Não usar em nenhum artefato: **tag**, **rotina**, **agenda de recebimento**, **doca**, **prioridade de regra**, **prévia**, **item** (no sentido de produto), **Novo lote** (lote cadastrado à mão).
