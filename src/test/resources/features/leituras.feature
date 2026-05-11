Feature: Leituras de Consumo - API
  Como QA
  Eu quero validar os endpoints de Leituras
  Para garantir qualidade e governanca da API

  Background:
    Given a clean API base

  Scenario: Registrar leitura com dados validos (201)
    Given que eu possuo um token JWT valido
    And eu possuo uma unidade de teste criada
    When eu envio um POST para "/api/leituras" com o corpo JSON valido:
      """
      { "unidadeId": ${unidadeId}, "volumeM3": 1.5, "dataHoraLeitura": null, "observacao": "Leitura inicial" }
      """
    Then a resposta deve ter status 201
    And o corpo deve obedecer ao schema "schemas/leitura-object-schema.json"

  Scenario: Registrar leitura com dados invalidos (400)
    Given que eu possuo um token JWT valido
    And eu possuo uma unidade de teste criada
    When eu envio um POST para "/api/leituras" com o corpo JSON valido:
      """
      { "unidadeId": ${unidadeId}, "volumeM3": 0.0 }
      """
    Then a resposta deve ter status 400
    And o corpo deve conter a mensagem de erro de validacao

  Scenario: Listar leituras retorna 200 (contrato valido)
    When eu envio um GET para "/api/leituras"
    Then a resposta deve ter status 200
    And o corpo deve obedecer ao schema "schemas/leituras-list-schema.json"

  Scenario: Obter resumo de consumo da unidade retorna 200 (contrato valido)
    Given que eu possuo um token JWT valido
    And eu possuo uma unidade de teste criada
    And eu envio um POST para "/api/leituras" com o corpo JSON valido:
      """
      { "unidadeId": ${unidadeId}, "volumeM3": 1.2, "dataHoraLeitura": null, "observacao": "Leitura para resumo" }
      """
    When eu envio um GET para "/api/leituras/unidade/${unidadeId}/resumo?dataInicio=2000-01-01T00:00:00&dataFim=2100-01-01T00:00:00"
    Then a resposta deve ter status 200
    And o corpo deve obedecer ao schema "schemas/consumo-resumo-schema.json"
