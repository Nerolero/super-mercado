# Descrição do domínio — LoteTag

## O problema do gerente

O **gerente** de uma loja de supermercado é responsável por tudo o que entra e sai da prateleira. Seu maior risco é a **validade**: um laticínio esquecido no fundo da câmara fria vence, vira prejuízo e, se for vendido, vira problema sanitário. Quando a Anvisa publica um **comunicado** de recall, ele precisa saber em minutos quais **lotes** daquele **produto** comprou, onde estão e quantas unidades ainda restam.

A loja faz parte de uma **cooperativa**: uma rede de mercados associados que compram juntos. A loja compra só dos **centros de distribuição (CDs)** da cooperativa, que são os seus **fornecedores**; os CDs compram direto da indústria. A indústria aparece no sistema como **fabricante** do produto: é ela que numera os lotes e pode anunciar um recall.

O LoteTag atende **uma loja** e **dois usuários**: o **gerente**, que cuida de compras, validade, recall e promoções, e o **caixa**, que registra as **vendas**. O gerente também pode vender. Cada um entra com o seu **perfil**, que decide o que vê. A quantidade de um lote muda por **venda**, **descarte**, **devolução** e **recall**.

## Subdomínios

| Subdomínio | Tipo | Módulo do D5 | O que cobre |
|---|---|---|---|
| Estoque | **Principal** | dominio-estoque | Categoria, Produto, Fornecedor, Compra (com a conferência de recebimento), Lote, Tarefa recorrente e Tarefa |
| Qualidade | Suporte | dominio-qualidade | Recall, Devolução |
| Comercial | Suporte | dominio-comercial | Promoção, Venda |

Qualidade e Comercial dependem de Estoque, e nunca o contrário. Por isso Compra e Lote ficam no mesmo subdomínio: a conferência de recebimento cria os lotes sem depender de outro módulo. Os perfis de Caixa e Gerente (autorização) ficam no módulo dominio-compartilhado. A venda fica em Comercial porque usa o preço final das promoções e dá baixa nos lotes de Estoque, e Comercial pode depender de Estoque; as notificações não têm modelagem própria.

O subdomínio principal (Estoque) é o que diferencia o LoteTag de uma planilha: saber, a cada dia, o **status** de cada lote, a **ordem de saída (FEFO)** e quais **tarefas** o gerente precisa fazer hoje.

## Fluxo 1 — da compra ao lote (Estoque)

O gerente registra uma **compra** a um **fornecedor**, um CD da cooperativa (identificado por CNPJ único), com os **itens da compra**: produto, quantidade prevista (sempre maior que zero) e custo unitário, além da **entrega prevista**. A compra nasce **Pendente** e pode ser editada ou **Cancelada** enquanto estiver pendente.

Quando a mercadoria chega, o gerente faz a **conferência de recebimento**. Para cada item ele informa a quantidade recebida, o número do lote do fabricante, a **validade**, o **local** de entrada e o **estado do item conferido**:

- **OK**: chegou tudo; vira lote.
- **Divergência**: chegou menos que o previsto; vira lote com a quantidade recebida, e a falta fica registrada na compra (não gera devolução, porque não foi recebida).
- **Avariado** ou **Recusado**: não vira lote e gera automaticamente uma **devolução** ao CD.

O número do lote é único por produto e fornecedor. Ao concluir, a compra passa a **Recebida** e não volta atrás. **Lote nenhum é cadastrado à mão**: todo lote tem compra, fornecedor e data de entrega, e é essa rastreabilidade que permite o recall e as devoluções.

## Fluxo 2 — do lote à tarefa (Estoque)

Cada produto pertence a uma só **categoria** e tem um **estoque mínimo**. O **estoque disponível** é a soma dos lotes ativos e perto do vencimento; quando fica abaixo do mínimo, o produto aparece como **item em falta**, com a compra pendente que o repõe, se houver.

O **status do lote** é calculado pela validade e pelos **dias restantes**: **Ativo**, **Perto do vencimento** (7 dias ou menos) ou **Vencido**. **Bloqueado** e **Em recall** prevalecem sobre esses; **Esgotado** indica quantidade zero. A **ordem de saída (FEFO)** lista os lotes disponíveis do que vence primeiro para o que vence por último.

Para não depender da memória do gerente, cada categoria tem **tarefas recorrentes**. Uma tarefa recorrente tem um **gatilho** (quantos dias antes da validade) e uma **ação**: Retirar da prateleira, Revisar o lote, Aplicar desconto (%) ou Bloquear lote. No dia do gatilho, o sistema gera uma **tarefa** para cada lote da categoria, com prazo nesse dia, sem nunca gerar duas tarefas da mesma tarefa recorrente para o mesmo lote. Lotes bloqueados ou em recall não geram tarefas. Quando o gerente marca a tarefa como feita, a ação é executada: "Aplicar desconto" cria uma **promoção** do lote; "Bloquear lote" faz o **bloqueio**. Uma tarefa não feita no prazo fica **Atrasada**.

O gerente também pode bloquear um lote (com motivo) ou registrar um **descarte** (Vencido ou Avariado), que nunca passa da quantidade do lote.

## Fluxo 3 — promoções (Comercial)

Uma **promoção** tem um **alvo** (categoria, produto ou lote), um desconto de 1% a 90% e uma **vigência** cujo fim é depois do início. Lotes vencidos, bloqueados ou em recall ficam fora de qualquer promoção, e um lote não pode ter duas promoções de lote ativas. A **origem da promoção** é Manual ou Tarefa recorrente; a de tarefa recorrente vale do gatilho até a véspera da retirada da prateleira. O **status da promoção** só avança: Agendada → Ativa → Encerrada, ou Agendada → Cancelada. O **preço final** acumula os descontos em sequência (lote → produto → categoria): o Leite Integral 1L do lote L2311-045 sai de R$ 5,49 por R$ 3,65.

## Fluxo 4 — do recall ao encerramento (Qualidade)

Um **recall** começa com um **comunicado** da Anvisa, do fabricante ou da cooperativa (número único, origem, tipo, motivo e gravidade). O sistema lista os **lotes comprados do produto**, inclusive os esgotados, e o gerente seleciona os afetados. Esses lotes são bloqueados **em cascata**: saem da ordem de saída, das promoções (as de lote são encerradas) e da geração de tarefas.

A **etapa do recall** só avança: Registrado → Bloqueado → Recolhendo → Encerrado. No **recolhimento**, o gerente registra as unidades recolhidas em cada local, nunca mais que o a recolher. O recall só é encerrado com todas as unidades recolhidas e o **destino final** escolhido (Devolução ao fornecedor ou Descarte).

## Fluxo 5 — devoluções (Qualidade)

Uma **devolução** volta para o CD e está sempre ligada a uma compra e a um produto recebido nela. A quantidade não passa do recebido menos o já devolvido, e o **motivo da devolução** é obrigatório (Avariado, Vencido, Recall, Recusado na conferência ou Outro). A **situação da devolução** só avança: Aberta → Enviada ao fornecedor → Concluída. O relatório de devoluções agrupa por motivo e período, com valor pelo custo da compra.

## Fluxo 6 — vendas no caixa (Comercial)

O **caixa** abre uma **venda** e lê o código de barras de cada produto. Para cada **item da venda**, o sistema escolhe o lote pela **ordem de saída (FEFO)** e cobra o **preço final** daquele lote, já com as promoções. Lote vencido, bloqueado, em recall ou esgotado não é vendido; se o estoque disponível não basta, o item é recusado. Se a quantidade sair de dois lotes, o item vira uma linha por lote, cada uma com o seu preço. Antes de fechar, o caixa pode **cancelar item**. Ao **fechar a venda**, ele registra a **forma de pagamento** (dinheiro, cartão de débito, cartão de crédito ou Pix, sem integração real) e acontece a **baixa por venda** nos lotes. A venda fechada fica Concluída e não é cancelada nesta versão. A qualquer momento o caixa pode fazer uma **consulta de preço**.

Depois da venda, o estoque disponível do produto cai; se ficar abaixo do mínimo, ele aparece como **item em falta** para o gerente.

## Notificações

O sistema avisa o gerente por **notificações** (tarefas do dia, itens em falta, compras que chegam hoje, lotes que ficaram perto do vencimento, comunicados de recall). Uma notificação pode ser lida ou arquivada; ela não substitui a tarefa.
