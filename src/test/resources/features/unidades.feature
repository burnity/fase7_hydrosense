Feature: Unidades de Consumo - API
  Como QA
  Eu quero validar os endpoints de Unidades
  Para garantir qualidade e governanca da API

  Background:
    Given a clean API base

  Scenario: Criar unidade com dados validos (201)
    Given que eu possuo um token JWT valido
    When eu envio um POST para "/api/unidades" com o corpo JSON valido:
      """
      {
        "endereco": "Rua das Flores, 123",
        "tipo": "RESIDENCIAL",
        "numeroHabitantes": 3,
        "areaM2": 80.5
      }
      """
    Then a resposta deve ter status 201
    And o corpo deve conter o campo "id"

  Scenario: Criar unidade com dados invalidos (400)
    Given que eu possuo um token JWT valido
    When eu envio um POST para "/api/unidades" com o corpo JSON valido:
      """
      {
        "endereco": "",
        "tipo": "RESIDENCIAL",
        "numeroHabitantes": -1,
        "areaM2": -10
      }
      """
    Then a resposta deve ter status 400
    And o corpo deve conter a mensagem de erro de validacao

  Scenario: Listar unidades retorna 200 (contrato valido)
    When eu envio um GET para "/api/unidades"
    Then a resposta deve ter status 200
    And o corpo deve obedecer ao schema "schemas/unidades-schema.json"

  Scenario: Criar unidade sem autenticacao retorna 401 ou 403
    When eu envio um POST nao autenticado para "/api/unidades" com o corpo JSON:
      """
      { "endereco": "Av. Brasil, 100", "tipo": "COMERCIAL", "numeroHabitantes": 0, "areaM2": 300 }
      """
    Then a resposta deve ter status 401 ou 403
