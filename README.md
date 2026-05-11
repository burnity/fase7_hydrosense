# HydroSense - Automação de Testes e QA (ESG)

Este repositório contém o projeto de automação de testes E2E e de API para o ecossistema HydroSense, uma solução focada em monitoramento hídrico e sustentabilidade (ESG). O objetivo é garantir a integridade das regras de negócio, segurança e contratos das APIs por meio de uma esteira de QA robusta (local e CI/CD).

## 🚀 Requisitos atendidos na entrega
- Escrita BDD: 13 cenários de teste em Gherkin (superando o mínimo exigido de 3).
- Testes de API com REST Assured: validação de Status Code, corpo (JSON) e contratos por JSON Schema em todas as rotas principais (Auth, Unidades, Leituras e Alertas).
- Containerização: Docker e Docker Compose para subir o banco PostgreSQL e a aplicação (opcional) em ambiente isolado.
- CI/CD: Pipeline no GitHub Actions executando todos os cenários a cada push/PR na branch principal, publicando relatórios como artefatos.

## 🛠️ Tecnologias utilizadas
- Java 17 / Spring Boot 3
- Cucumber (BDD)
- REST Assured & JSON Schema Validator
- PostgreSQL (via Docker)
- Flyway (migrações)
- JJWT (JWT 0.12.x)
- GitHub Actions (Pipeline CI)

## Organização dos artefatos de teste
- `src/test/resources/features/` — arquivos `.feature` com os 13 cenários Gherkin.
- `src/test/resources/schemas/` — contratos JSON usados nas validações de API.
- `src/test/java/br/com/fiap/hydrosense/bdd/` — Step Definitions, Runner e configuração do Cucumber.

Exemplo do step de validação por schema (matchesJsonSchemaInClasspath):
```java
// src/test/java/br/com/fiap/hydrosense/bdd/StepDefinitions.java
@And("o corpo deve obedecer ao schema {string}")
public void o_corpo_deve_obedecer_ao_schema(String schemaPath) {
    lastResponse.then().assertThat().body(matchesJsonSchemaInClasspath(schemaPath));
}
```

##  Como executar a suíte de testes localmente

### 1) Pré‑requisitos
- Docker Desktop (ou compatível)
- JDK 17+
- Maven Wrapper já incluído no projeto (`mvnw`/`mvnw.cmd`)

### 2) Iniciar o banco de dados (PostgreSQL)
```bash
docker compose up -d db
```

### 3) Rodar os testes (Maven)
O Spring Boot será iniciado em porta aleatória e os cenários BDD rodarão contra o banco local.

- Windows (PowerShell/CMD):
```
.\mvnw.cmd clean test
```


### 4) Visualizar o relatório de QA
Após a execução, abra no navegador:
```
target/cucumber-reports.html
```

##  Execução via Pipeline (CI/CD)
- Workflow principal: `.github/workflows/main.yml`.
- Disparo: `push`/`pull_request` para `main`.
- O pipeline:
  - Sobe um serviço PostgreSQL (Docker no runner).
  - Prepara o JDK 17.
  - Executa `./mvnw clean test`.
  - Publica os artefatos:
    - `cucumber-report` → `target/cucumber-reports.html`
    - `surefire-reports` → `target/surefire-reports/`

Acesse a aba “Actions” do repositório no GitHub; ao final do job, os artefatos ficam disponíveis para download.

## Configuração de ambiente
- Amostra de variáveis: `.env.example` (não suba `.env` real).
- Datas em UTC (sufixo `Z`) padronizadas nos DTOs e nas respostas de erro.
- JWT Secret: valor Base64 (≥ 256 bits) configurado em `application.properties`, com possibilidade de sobrescrita por variáveis de ambiente (`SPRING_SECURITY_JWT_SECRET`/`JWT_SECRET`).


