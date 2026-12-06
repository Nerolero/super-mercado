# Decisões do projeto

Registro das decisões do grupo (plano de trabalho, tarefas 0.1, 0.4 e 1.3). Uma decisão muda só por registro novo nesta página, com data.

| # | Decisão | Situação | Origem |
|---|---|---|---|
| D1 | Escopo: uma única loja. ~~O gerente é o único usuário.~~ Substituída por D20. | Decidido | Plano, premissas |
| D2 | 9 funcionalidades: compras, produtos, fornecedores, lotes, categorias, tarefas recorrentes, recall, devoluções e promoções. | Decidido | Plano, seção 2.2 |
| D3 | Categorias substituem as tags; cada produto pertence a uma só categoria. | A confirmar com o professor | Plano, pergunta 1 |
| D4 | "Compra" é o nome provisório da remessa que o mercado adquire. | A confirmar com o professor | Plano, pergunta 1 |
| D5 | Distribuição: 1 funcionalidade média + 2 baixas por pessoa (produtos, devoluções e promoções tratadas como baixas). | A confirmar com o professor | Plano, pergunta 2 |
| D6 | Base técnica: framework D5 (Java 25, Spring Boot 4.1, Spring Data JPA, Maven, Cucumber), projeto criado pelo gerador do D5. | Decidido | Plano, seção 1 |
| D7 | Três subdomínios: Estoque (principal), Qualidade (suporte) e Comercial (suporte; inclui a Venda, ver D22). Qualidade e Comercial dependem de Estoque, nunca o contrário; por isso Compra e Fornecedor ficam em Estoque. | Decidido | Plano, seção 3 |
| D8 | Frontend do gerador: Angular (coincide com o slide do professor). Na versão crua, o Swagger UI é a camada web. | Recomendado; a confirmar no grupo e com o professor | Plano, tarefa 0.4 e pergunta 4 |
| D9 | Língua do código: domínio em português, com os nomes do glossário (como no tutorial do D5). | Decidido | Plano, tarefa 1.3 |
| D10 | Exceção de domínio única e mensagens de erro em português. | Decidido | Plano, tarefa 3.6 |
| D11 | "Perto do vencimento" = faltam 7 dias ou menos para a validade. | Proposta | Protótipo |
| D12 | ~~Saída por venda fica fora do escopo.~~ Substituída por D21. | Substituída | Protótipo |
| D13 | Descontos de promoções se acumulam em sequência (lote → produto → categoria). | Proposta | Protótipo |
| D14 | "Local" (Área de vendas, Depósito, Câmara fria) é termo do glossário: a soma dos locais é igual à quantidade do lote. | Proposta | Protótipo |
| D15 | Etapas do recall: Registrado → Bloqueado → Recolhendo → Encerrado; o destino final é escolhido durante o recolhimento e é obrigatório para encerrar. | Proposta | Protótipo |
| D16 | Tarefa recorrente: a tarefa nasce no dia do gatilho, com prazo nesse dia; ao marcar como feita, a ação é executada ("Aplicar desconto" cria a promoção do lote). | Proposta | Protótipo |
| D17 | A ação "Alertar o gerente" do plano (seção 6) passa a se chamar "Revisar o lote", porque o glossário proíbe "Alerta" como sinônimo de tarefa. | Proposta | Glossário |
| D18 | Data de referência dos exemplos (protótipo, glossário e cenários): quarta, 18/11/2026. | Decidido | Protótipo |
| D19 | Todo trabalho com IA é guardado na pasta ia/, com data no nome. | Decidido | Plano, tarefa 0.6 |
| D20 | Dois usuários: Gerente e Caixa, cada um com o seu perfil no login. O Caixa só acessa a tela de venda; o Gerente acessa tudo, inclusive a venda. | Decidido pelo grupo; a confirmar com o professor | Grupo, 06/12/2026 |
| D21 | A venda dá baixa nos lotes pela ordem FEFO, cobrando o preço final de cada lote. Lote vencido, bloqueado, em recall ou esgotado não é vendido. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D22 | Venda fica no subdomínio Comercial (usa as promoções e depende de Estoque para a baixa, sem ciclo entre módulos). | Proposta | Grupo, 06/12/2026 |
| D23 | O caixa registra a venda, cancela item antes de fechar e consulta preço. Venda fechada não é cancelada nesta versão. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D24 | A venda registra a forma de pagamento (dinheiro, cartão de débito, cartão de crédito, Pix), sem integração real. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D25 | "Venda" é o nome do que o cliente leva no caixa; "Compra" continua sendo só o que o mercado compra do fornecedor. | Decidido | Glossário |
| D26 | Vendas são uma 10ª funcionalidade: falta definir a complexidade (provavelmente média) e quem fica com ela, porque muda a distribuição "1 média + 2 baixas por pessoa". | Pendente no grupo; levar ao professor | Grupo, 06/12/2026 |
| D27 | A loja é associada a uma cooperativa: compra só dos CDs da cooperativa, e os CDs compram da indústria. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D28 | "Fornecedor" é o CD da cooperativa (pode haver mais de um). A indústria é o "Fabricante", informado no produto e possível origem de recall. Devoluções voltam ao CD. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D29 | Recall pode ter origem Anvisa, Fabricante ou Cooperativa. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D30 | Gestão financeira (abertura e fechamento de caixa, contas a pagar, conciliação bancária, relatórios financeiros) fica fora do escopo. A venda só registra a forma de pagamento. | Decidido pelo grupo (falta de tempo); evolução futura | Grupo, 06/12/2026 |
| D31 | Emissão fiscal fica fora do escopo. Na venda ao consumidor o documento seria a NFC-e (modelo 65); na entrada, a loja recebe NF-e (modelo 55) do CD. A emissão real exige certificado digital e autorização da SEFAZ. Evolução futura: preencher a conferência com o XML da NF-e do CD (grupo de rastreabilidade com lote e validade). | Decidido pelo grupo (falta de tempo); evolução futura | Grupo, 06/12/2026 |
| D32 | Indicadores de giro (alta rotatividade), estoque máximo e relatório de perdas em R$ ficam como evolução futura; hoje o sistema cobre falta (estoque mínimo) e perda por validade (status, tarefas, promoções, descarte). | Decidido pelo grupo (falta de tempo) | Grupo, 06/12/2026 |
