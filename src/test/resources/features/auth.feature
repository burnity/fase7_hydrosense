Feature: Autenticacao - API
  Como QA
  Eu quero validar os endpoints de autenticacao
  Para garantir seguranca e governanca

  Background:
    Given a clean API base

  Scenario: Autenticar usuario com credenciais validas (200)
    Given existe um usuario com email "qa.login@test.com" e senha "Senha@123"
    When eu envio um POST publico para "/api/auth/login" com o corpo JSON:
      """
      { "email": "${emailLogin}", "senha": "${senhaLogin}" }
      """
    Then a resposta deve ter status 200
    And o corpo deve obedecer ao schema "schemas/auth-response-schema.json"

  Scenario: Registrar usuario com email duplicado retorna 400 (erro padronizado)
    When eu realizo um registro valido e repito o mesmo registro
    Then a resposta deve ter status 400
    And o corpo deve obedecer ao schema "schemas/error-schema.json"

  Scenario: Acessar endpoint protegido sem token retorna 401 ou 403
    When eu envio um GET protegido para "/api/auth/me" sem token
    Then a resposta deve ter status 401 ou 403
