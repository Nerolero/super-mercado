# Decisões do projeto

Registro das decisões do grupo (plano de trabalho, tarefas 0.1, 0.4 e 1.3). Uma decisão muda só por registro novo nesta página, com data.

| # | Decisão | Situação | Origem |
|---|---|---|---|
| D1 | Escopo: uma única loja. ~~O gerente é o único usuário.~~ Substituída por D20. | Decidido | Plano, premissas |
| D2 | ~~9 funcionalidades: compras, produtos, fornecedores, lotes, categorias, tarefas recorrentes, recall, devoluções e promoções.~~ | Obsoleta (D33) | Plano, seção 2.2 |
| D3 | ~~Categorias substituem as tags; cada produto pertence a uma só categoria.~~ | Obsoleta (D33) | Plano, pergunta 1 |
| D4 | ~~"Compra" é o nome provisório da remessa que o mercado adquire.~~ | Obsoleta (D33) | Plano, pergunta 1 |
| D5 | Distribuição: 1 funcionalidade média + 2 baixas por pessoa (produtos, devoluções e promoções tratadas como baixas). | A confirmar com o professor | Plano, pergunta 2 |
| D6 | Base técnica: framework D5 (Java 25, Spring Boot 4.1, Spring Data JPA, Maven, Cucumber), projeto criado pelo gerador do D5. | Decidido | Plano, seção 1 |
| D7 | ~~Três subdomínios: Estoque (principal), Qualidade (suporte) e Comercial (suporte; inclui a Venda, ver D22). Qualidade e Comercial dependem de Estoque, nunca o contrário; por isso Compra e Fornecedor ficam em Estoque.~~ | Obsoleta (D33) | Plano, seção 3 |
| D8 | Frontend do gerador: Angular (coincide com o slide do professor). Na versão crua, o Swagger UI é a camada web. | Recomendado; a confirmar no grupo e com o professor | Plano, tarefa 0.4 e pergunta 4 |
| D9 | Língua do código: domínio em português, com os nomes do glossário (como no tutorial do D5). | Decidido | Plano, tarefa 1.3 |
| D10 | Exceção de domínio única e mensagens de erro em português. | Decidido | Plano, tarefa 3.6 |
| D11 | "Perto do vencimento" = faltam 7 dias ou menos para a validade. | Proposta | Protótipo |
| D12 | ~~Saída por venda fica fora do escopo.~~ Substituída por D21. | Substituída | Protótipo |
| D13 | Descontos de promoções se acumulam em sequência (lote → produto → categoria). | Proposta | Protótipo |
| D14 | ~~"Local" (Área de vendas, Depósito, Câmara fria) é termo do glossário: a soma dos locais é igual à quantidade do lote.~~ | Obsoleta (D33) | Protótipo |
| D15 | Etapas do recall: Registrado → Bloqueado → Recolhendo → Encerrado; o destino final é escolhido durante o recolhimento e é obrigatório para encerrar. | Proposta | Protótipo |
| D16 | ~~Tarefa recorrente: a tarefa nasce no dia do gatilho, com prazo nesse dia; ao marcar como feita, a ação é executada ("Aplicar desconto" cria a promoção do lote).~~ | Obsoleta (D33) | Protótipo |
| D17 | ~~A ação "Alertar o gerente" do plano (seção 6) passa a se chamar "Revisar o lote", porque o glossário proíbe "Alerta" como sinônimo de tarefa.~~ | Obsoleta (D33) | Glossário |
| D18 | Data de referência dos exemplos (protótipo, glossário e cenários): quarta, 18/11/2026. | Decidido | Protótipo |
| D19 | Todo trabalho com IA é guardado na pasta ia/, com data no nome. | Decidido | Plano, tarefa 0.6 |
| D20 | Dois usuários: Gerente e Caixa, cada um com o seu perfil no login. O Caixa só acessa a tela de venda; o Gerente acessa tudo, inclusive a venda. | Decidido pelo grupo; a confirmar com o professor | Grupo, 06/12/2026 |
| D21 | A venda dá baixa nos lotes pela ordem FEFO, cobrando o preço final de cada lote. Lote vencido, bloqueado, em recall ou esgotado não é vendido. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D22 | ~~Venda fica no subdomínio Comercial (usa as promoções e depende de Estoque para a baixa, sem ciclo entre módulos).~~ | Obsoleta (D33) | Grupo, 06/12/2026 |
| D23 | O caixa registra a venda, cancela item antes de fechar e consulta preço. Venda fechada não é cancelada nesta versão. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D24 | A venda registra a forma de pagamento (dinheiro, cartão de débito, cartão de crédito, Pix), sem integração real. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D25 | ~~"Venda" é o nome do que o cliente leva no caixa; "Compra" continua sendo só o que o mercado compra do fornecedor.~~ | Obsoleta (D33) | Glossário |
| D26 | ~~Vendas são uma 10ª funcionalidade: falta definir a complexidade (provavelmente média) e quem fica com ela, porque muda a distribuição "1 média + 2 baixas por pessoa".~~ | Obsoleta (D33) | Grupo, 06/12/2026 |
| D27 | ~~A loja é associada a uma cooperativa: compra só dos CDs da cooperativa, e os CDs compram da indústria.~~ | Obsoleta (D33) | Grupo, 06/12/2026 |
| D28 | ~~"Fornecedor" é o CD da cooperativa (pode haver mais de um). A indústria é o "Fabricante", informado no produto e possível origem de recall. Devoluções voltam ao CD.~~ | Obsoleta (D33) | Grupo, 06/12/2026 |
| D29 | Recall pode ter origem Anvisa, Fabricante ou Cooperativa. | Decidido pelo grupo | Grupo, 06/12/2026 |
| D30 | Gestão financeira (abertura e fechamento de caixa, contas a pagar, conciliação bancária, relatórios financeiros) fica fora do escopo. A venda só registra a forma de pagamento. | Decidido pelo grupo (falta de tempo); evolução futura | Grupo, 06/12/2026 |
| D31 | Emissão fiscal fica fora do escopo. Na venda ao consumidor o documento seria a NFC-e (modelo 65); na entrada, a loja recebe NF-e (modelo 55) do CD. A emissão real exige certificado digital e autorização da SEFAZ. Evolução futura: preencher a conferência com o XML da NF-e do CD (grupo de rastreabilidade com lote e validade). | Decidido pelo grupo (falta de tempo); evolução futura | Grupo, 06/12/2026 |
| D32 | Indicadores de giro (alta rotatividade), estoque máximo e relatório de perdas em R$ ficam como evolução futura; hoje o sistema cobre falta (estoque mínimo) e perda por validade (status, tarefas, promoções, descarte). | Decidido pelo grupo (falta de tempo) | Grupo, 06/12/2026 |
| D33 | `docs/dominio.md` é a fonte única do domínio (todo abastecimento vem do CD, Motor EDR, 8 contextos). Substitui o modelo LoteTag: D2, D3, D4, D7, D14, D16, D17, D22, D25, D26, D27 e D28 ficam obsoletas. `docs/glossario.md`, `referencia-dominio/` e os `.feature` de compras, fornecedores, tarefas recorrentes e categorias foram removidos. | Decidido | Luís, 08/12/2026 (P10) |
| D34 | Tipos dos subdomínios: principais Motor EDR e Rastreabilidade; suporte Reposição, Comercial, Catálogo e Devoluções; genéricos Vendas (PDV) e Acesso. | Decidido | Luís, 08/12/2026 (P8) |
| D35 | O contexto Estoque é absorvido por Rastreabilidade: o saldo do SKU é a soma das quantidades dos lotes ativos. | Decidido | Luís, 08/12/2026 (P4) |
| D36 | Validade próxima = faltam 7 dias ou menos para a validade. | Decidido | Luís, 08/12/2026 (P9a) |
| D37 | Situação do lote: ATIVO, EM_QUARENTENA, ESGOTADO, VENCIDO, DEVOLVIDO, DESCARTADO. | Provisória; falta Tomás confirmar | Luís, 08/12/2026 (P9a) |
| D38 | Motivo da perda: AVARIA, QUEBRA, FURTO, VENCIMENTO. | Decidido | Luís, 08/12/2026 (P9a) |
| D39 | O Dashboard do Gerente é só leitura e não conta para a cota. | Decidido | Luís, 08/12/2026 (P1b) |
| D40 | Sobreposições do tema da Pessoa 2: entrada por XML/GS1 → Recebimento de Carga; ajuste e baixa → Controle de Inventário; alerta → Dashboard + evento `ValidadeProxima`. Gerenciar Lotes fica com cadastro manual, FEFO e listagem. | Decidido | Luís, 08/12/2026 (P2a) |
| D41 | Categorias são uma lista inicial fixa (migração SQL); não há funcionalidade de Categorias. | Decidido | Luís, 08/12/2026 (P3) |
| D42 | Integrações externas: só o dígito verificador do GTIN é validado (regra pública GS1, sem rede); consulta ao CCG, XML da NF-e e GS1 ficam atrás de interfaces com implementação simples. | Decidido | Luís, 08/12/2026 (P5) |
| D43 | Período do giro diário e fórmula da Sugestão de Reposição: pendentes (Reposição não está na cota de Luís). | Pendente | Luís, 08/12/2026 (P9a) |
| D44 | Ajuste de inventário e baixa por perda são comportamentos do Lote (`ajustarQuantidade`, `baixarPorPerda`), não agregados separados. | Decidido | Luís, 08/12/2026 |
| D45 | `precoDeVenda` fica no SKU (Catálogo); Comercial lê o preço pelo `SkuId`. Diverge de `docs/dominio.md` §4.1, que põe "Preço de venda" em Comercial. | Decidido | Luís, 08/12/2026 |
| D46 | Campos dos eventos de Rastreabilidade: `ValidadeProxima` (lote, SKU, validade), `EstoqueBaixo` (SKU, saldo), `StatusDoLoteAlterado` (lote, situação anterior, situação nova, data/hora). `UnidadeDeMedida`: UN, KG, L. | Decidido | Luís, 08/12/2026 |
| D47 | Arquivos `.feature` sem passos implementados ficam em `src/test/resources/features/` do módulo dono (fora do pacote lido pelo runner Cucumber), para o `mvnw.cmd test` passar. Na sessão de cada funcionalidade, o `.feature` é reescrito e movido para `src/test/resources/br/edu/cesar/supermercado/dominio/<contexto>/`, onde passa a rodar (RED → GREEN). | Decidido | Luís, 08/12/2026 |
| D48 | Identidade da entidade: o ID é sempre informado no construtor; quem gera o ID é o serviço. | Decidido | Luís, 08/12/2026 |
| D49 | Tempo: o código recebe um `java.time.Clock` injetado; os testes fixam o relógio em 18/11/2026. | Decidido | Luís, 08/12/2026 |
| D50 | Testes de rejeição verificam o tipo da exceção e a mensagem exata. | Decidido | Luís, 08/12/2026 |
| D51 | `obter` do repositório devolve `Optional`; se o agregado não existe, o serviço rejeita com uma mensagem do domínio. | Decidido | Luís, 08/12/2026 |
| D52 | Não há serviços **de domínio** que só repassam chamadas ao repositório; serviço de domínio só para comportamento real do domínio. Os serviços **de aplicação** (`XServicoAplicacao`) são exigidos pelas aulas (L11) e não entram nesta proibição (esclarecido em 08/12/2026). | Decidido | Luís, 08/12/2026 |
| D53 | Dublês de teste: Mockito. | Decidido | Luís, 08/12/2026 |
| D54 | Persistência: classes JPA separadas + mapeador em `infraestrutura`; o domínio não tem anotações JPA nem construtor vazio. | Decidido | Luís, 08/12/2026 |
| D55 | Camada de aplicação (aulas 11 e 12): comandos vão controller → `XServicoAplicacao` (`@Transactional`) → serviço de domínio; consultas vão `XServicoAplicacao` → `XRepositorioAplicacao`, devolvendo projeções `XResumo`. | Decidido | Luís, 08/12/2026 |
| D56 | Padrões de projeto: Luís — Iterator (`OrdemDeSaida`, Gerenciar Lotes) e Template Method (`MovimentacaoDeLote`, Controle de Inventário); William — Strategy, Decorator, Observer. | Decidido | Luís, 08/12/2026 |
| D69 | Leituras de lotes: `backend/lote/pesquisa` usa a projeção `LoteResumo` (JPQL com `CASE` sobre a data de hoje; a regra da situação é repetida só no lado de leitura); `backend/lote/ordem-de-saida` passa pela `OrdemDeSaida` do domínio (Iterator). | Decidido | Luís, 08/12/2026 |
| D70 | Situação do lote: quantidade 0 → ESGOTADO (prevalece sobre VENCIDO); validade anterior a hoje → VENCIDO; validade igual a hoje → ATIVO (vence ao fim do dia). O cadastro aceita validade igual a hoje. | Decidido | Luís, 08/12/2026 |
| D71 | Número do lote é único por SKU: "Já existe um lote com este número para o SKU" (também `UNIQUE(NUMERO, SKU_ID)` no banco). | Decidido | Luís, 08/12/2026 |
| D72 | Ordem FEFO com a mesma validade: menor número do lote primeiro. | Decidido | Luís, 08/12/2026 |
| D73 | Numeração das migrações Flyway por integrante (convenção do grupo): Luís usa V100–V199; a migração do Lote é `V100__LOTE.sql`. | Decidido | Luís, 08/12/2026 |
| D74 | Controle de Inventário: cada movimentação (ajuste ou baixa) guarda tipo, quantidade e motivo (só na baixa) e fica registrada no lote, na ordem (tabela `MOVIMENTACAO_LOTE`, `V101`). Baixa com quantidade 0 ou negativa é recusada ("A quantidade da baixa deve ser maior que zero"). O detalhe do lote lista as movimentações. | Decidido | Luís, 08/12/2026 |
| D75 | GTIN do SKU: GTIN-8, -12, -13 ou -14, só dígitos, com dígito verificador GS1. O id do SKU (`SkuId`) é o próprio GTIN e não muda depois do cadastro. Mensagens: as de `gerenciar_produtos.feature`. | Decidido | Luís, 08/12/2026 |
| D76 | NCM obrigatório com 8 dígitos; CEST opcional, com 7 dígitos quando informado; ambos só dígitos. | Decidido | Luís, 08/12/2026 |
| D77 | SKU inativo não é editado ("SKU inativo não pode ser editado"); inativar duas vezes é recusado ("O SKU já está inativo"); há o comando reativar ("O SKU já está ativo"). | Decidido | Luís, 08/12/2026 |
| D78 | O SKU guarda a lista de `TagId` sem verificar se a tag existe; `TagId` fica em `dominio.catalogo.tag` (William cria o agregado Tag ali). | Decidido | Luís, 08/12/2026 |
| D79 | Categorias: lista fixa na migração `V102__CATEGORIA.sql` — LATICINIOS, GRAOS, CONGELADOS, HORTIFRUTI, LIMPEZA, BEBIDAS. | Decidido | Luís, 08/12/2026 |
