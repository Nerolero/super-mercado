# language: pt
Funcionalidade: Gerenciar lotes
  O gerente cadastra à mão os lotes de um SKU (número, validade e quantidade).
  A situação do lote é calculada pela data de hoje: sem quantidade, o lote está esgotado;
  com a validade já passada, está vencido; senão, está ativo (vence ao fim do dia da validade).
  A saída segue a ordem FEFO: só lotes ativos, do que vence primeiro ao que vence por último
  e, com a mesma validade, do menor número ao maior.

  Contexto:
    Dado que hoje é 18/11/2026
    E que o SKU "SKU-LEITE" tem os lotes:
      | lote      | validade   | quantidade |
      | L2310-900 | 16/11/2026 | 40         |
      | L2311-045 | 21/11/2026 | 120        |
      | L2311-051 | 21/11/2026 | 72         |
      | L2310-112 | 25/11/2026 | 60         |
      | L2310-033 | 25/11/2026 | 0          |
      | L2310-020 | 10/11/2026 | 0          |
      | L2311-020 | 28/11/2026 | 30         |

  Cenário: Cadastrar um lote
    Quando o gerente cadastra o lote "L2311-090" do SKU "SKU-LEITE" com validade 30/11/2026 e quantidade 48
    Então o lote "L2311-090" do SKU "SKU-LEITE" fica cadastrado com validade 30/11/2026 e quantidade 48
    E o lote "L2311-090" do SKU "SKU-LEITE" tem situação "ATIVO"

  Cenário: Cadastrar um lote que vence hoje
    Quando o gerente cadastra o lote "L2311-070" do SKU "SKU-LEITE" com validade 18/11/2026 e quantidade 15
    Então o lote "L2311-070" do SKU "SKU-LEITE" tem situação "ATIVO"

  Cenário: Mesmo número de lote em outro SKU
    Quando o gerente cadastra o lote "L2311-045" do SKU "SKU-QUEIJO" com validade 28/11/2026 e quantidade 30
    Então o lote "L2311-045" do SKU "SKU-QUEIJO" fica cadastrado com validade 28/11/2026 e quantidade 30

  Esquema do Cenário: Cadastro recusado
    Quando o gerente cadastra o lote "<lote>" do SKU "SKU-LEITE" com validade <validade> e quantidade <quantidade>
    Então a operação é recusada com a mensagem "<mensagem>"

    Exemplos:
      | lote      | validade   | quantidade | mensagem                                        |
      | L2311-090 | 30/11/2026 | 0          | A quantidade do lote deve ser maior que zero    |
      | L2311-090 | 30/11/2026 | -5         | A quantidade do lote deve ser maior que zero    |
      | L2311-090 | 17/11/2026 | 48         | A validade do lote não pode estar no passado    |
      | L2311-045 | 30/11/2026 | 48         | Já existe um lote com este número para o SKU    |

  Esquema do Cenário: Situação do lote
    Então o lote "<lote>" do SKU "SKU-LEITE" tem situação "<situacao>"

    Exemplos:
      | lote      | situacao |
      | L2311-045 | ATIVO    |
      | L2310-900 | VENCIDO  |
      | L2310-033 | ESGOTADO |
      | L2310-020 | ESGOTADO |

  Cenário: Ordem de saída FEFO
    Quando o gerente consulta a ordem de saída do SKU "SKU-LEITE"
    Então a ordem de saída é:
      | lote      |
      | L2311-045 |
      | L2311-051 |
      | L2310-112 |
      | L2311-020 |

  Cenário: Ordem de saída de SKU sem lotes ativos
    Quando o gerente consulta a ordem de saída do SKU "SKU-QUEIJO"
    Então a ordem de saída está vazia
