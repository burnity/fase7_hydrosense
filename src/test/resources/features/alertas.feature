Feature: Alertas - API
  Como QA
  Eu quero validar os endpoints de Alertas
  Para garantir qualidade e governanca da API

  Background:
    Given a clean API base

  Scenario: Listar alertas retorna 200 (contrato valido)
    When eu envio um GET para "/api/alertas"
    Then a resposta deve ter status 200
    And o corpo deve obedecer ao schema "schemas/alertas-list-schema.json"

  Scenario: Resolver alerta sem autenticacao retorna 401 ou 403
    When eu envio um PUT nao autenticado para "/api/alertas/1/resolver"
    Then a resposta deve ter status 401 ou 403
