# language: pt
Funcionalidade: Gerenciar devoluções
  Toda devolução é ligada a uma compra e a um produto recebido nela.

  Contexto:
    Dado que a compra "C-004" recebeu 120 unidades de "Leite Integral 1L"

  Cenário: Registrar devolução ligada a uma compra
    Quando o gerente registra a devolução de 10 unidades de "Leite Integral 1L" da compra "C-004" com motivo "Avariado"
    Então a devolução fica "Aberta"

  Cenário: Recusar quantidade acima do recebido menos o já devolvido
    Dado que já foram devolvidas 20 unidades de "Leite Integral 1L" da compra "C-004"
    Quando o gerente registra a devolução de 110 unidades de "Leite Integral 1L" da compra "C-004" com motivo "Avariado"
    Então a operação é recusada com a mensagem "Máximo permitido: 100 (recebido 120 − já devolvido 20)"

  Cenário: Exigir motivo
    Quando o gerente registra a devolução de 10 unidades de "Leite Integral 1L" da compra "C-004" sem motivo
    Então a operação é recusada com a mensagem "Informe o motivo"

  Cenário: Situação só avança
    Dado que existe a devolução "DV-006" "Enviada ao fornecedor"
    Quando o gerente tenta marcar a devolução "DV-006" como "Aberta"
    Então a operação é recusada com a mensagem "A situação da devolução só avança"
    Quando o gerente conclui a devolução "DV-006"
    Então a devolução "DV-006" fica "Concluída"

  Cenário: Relatório agrupa por motivo
    Dado que existem as devoluções:
      | devolução | motivo                  | quantidade |
      | DV-005    | Avariado                | 2          |
      | DV-006    | Avariado                | 12         |
      | DV-007    | Recusado na conferência | 40         |
    Quando o gerente gera o relatório de devoluções de 01/11/2026 a 18/11/2026
    Então o relatório mostra 14 unidades com motivo "Avariado" e 40 com motivo "Recusado na conferência"
