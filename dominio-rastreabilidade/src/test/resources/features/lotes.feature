# language: pt
# OBSOLETO: descreve o modelo antigo LoteTag (compras, fornecedores). Reescrever a partir de docs/dominio.md na sessão da funcionalidade.
Funcionalidade: Gerenciar lotes
  Todo lote nasce da conferência de uma compra. O status depende da validade,
  e bloqueado ou em recall prevalece. A saída segue a ordem FEFO.

  Contexto:
    Dado que hoje é 18/11/2026
    E que existem os lotes recebidos:
      | lote      | produto                       | quantidade | validade   |
      | L2310-900 | Leite Desnatado 1L            | 40         | 16/11/2026 |
      | L2311-045 | Leite Integral 1L             | 120        | 21/11/2026 |
      | L2310-112 | Peito de Frango Congelado 1kg | 60         | 25/11/2026 |
      | L2311-020 | Queijo Prato 500g             | 30         | 28/11/2026 |
      | L2310-070 | Arroz Branco 5kg              | 18         | 15/03/2027 |

  Cenário: Lote não é cadastrado sem compra conferida
    Quando o gerente tenta criar um lote sem compra conferida
    Então a operação é recusada com a mensagem "Lote só nasce da conferência de uma compra"

  Cenário: Número do lote é único por produto e fornecedor
    Dado que o lote "L2311-045" de "Leite Integral 1L" veio do fornecedor "CD Recife"
    Quando a conferência de outra compra do "CD Recife" informa o lote "L2311-045" para "Leite Integral 1L"
    Então a operação é recusada com a mensagem "Já existe um lote com este número para o produto e o fornecedor"

  Esquema do Cenário: Status por validade
    Então o lote "<lote>" tem status "<status>" e <dias> dias restantes

    Exemplos:
      | lote      | status              | dias |
      | L2310-900 | Vencido             | -2   |
      | L2311-045 | Perto do vencimento | 3    |
      | L2310-112 | Perto do vencimento | 7    |
      | L2311-020 | Ativo               | 10   |

  Cenário: Bloquear lote com motivo
    Quando o gerente bloqueia o lote "L2311-020" com motivo "Embalagem danificada"
    Então o lote "L2311-020" tem status "Bloqueado"
    E o lote "L2311-020" fica fora da ordem de saída

  Cenário: Lote bloqueado não pode ser editado
    Dado que o lote "L2311-020" está bloqueado
    Quando o gerente tenta alterar os locais do lote "L2311-020"
    Então a operação é recusada com a mensagem "Lote bloqueado ou em recall não pode ser editado"

  Cenário: Descarte maior que a quantidade é recusado
    Quando o gerente descarta 130 unidades do lote "L2311-045" com motivo "Avariado"
    Então a operação é recusada com a mensagem "O descarte não pode ser maior que a quantidade do lote"

  Cenário: Descarte reduz a quantidade do lote
    Quando o gerente descarta 40 unidades do lote "L2310-900" com motivo "Vencido"
    Então o lote "L2310-900" tem status "Esgotado"

  Cenário: Listar lotes na ordem FEFO
    Quando o gerente consulta a ordem de saída
    Então a ordem de saída é:
      | lote      |
      | L2311-045 |
      | L2310-112 |
      | L2311-020 |
      | L2310-070 |
