package br.com.fiap.hydrosense.bdd;

import br.com.fiap.hydrosense.HydroSenseApplication;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import io.cucumber.spring.CucumberContextConfiguration;
import io.cucumber.spring.ScenarioScope;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(classes = HydroSenseApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ScenarioScope
public class StepDefinitions {

    @LocalServerPort
    private int port;

    private Response lastResponse;
    private String bearerToken;
    private final Map<String, String> ctx = new HashMap<>();

    @Before
    public void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    private String applyTemplate(String input) {
        if (input == null) return null;
        String out = input;
        for (Map.Entry<String, String> e : ctx.entrySet()) {
            out = out.replace("${" + e.getKey() + "}", e.getValue());
        }
        return out;
    }

    @Given("a clean API base")
    public void a_clean_api_base() {
        // Nenhuma limpeza especifica necessaria; base configurada no @Before
    }

    @Given("que eu possuo um token JWT valido")
    public void que_eu_possuo_um_token_jwt_valido() {
        String email = "qa_" + UUID.randomUUID() + "@test.com";
        // Registrar usuario
        Response register = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "nome", "QA User",
                        "email", email,
                        "senha", "Senha@123"
                ))
                .post("/api/auth/register");
        Assertions.assertTrue(register.statusCode() == 201 || register.statusCode() == 200,
                "Registro deve retornar 201/200, obtido: " + register.statusCode());

        String token = register.jsonPath().getString("token");
        if (token == null || token.isEmpty()) {
            // fallback: efetuar login caso o registro nao retorne token
            Response login = RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body(Map.of(
                            "email", email,
                            "senha", "Senha@123"
                    ))
                    .post("/api/auth/login");
            Assertions.assertEquals(200, login.statusCode(), "Login deve retornar 200");
            token = login.jsonPath().getString("token");
        }
        Assertions.assertNotNull(token, "Token JWT nao pode ser nulo");
        bearerToken = "Bearer " + token;
    }

    @Given("existe um usuario com email {string} e senha {string}")
    public void existe_um_usuario_com_email_e_senha(String email, String senha) {
        // registra usuario publico (se ja existir, aceitaremos 400 como estado valido para prosseguir com login)
        Response register = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "nome", "QA Login",
                        "email", email,
                        "senha", senha
                ))
                .post("/api/auth/register");
        Assertions.assertTrue(register.statusCode() == 201 || register.statusCode() == 200 || register.statusCode() == 400,
                "Registro deve retornar 201/200 ou 400 (duplicado), obtido: " + register.statusCode());
        ctx.put("emailLogin", email);
        ctx.put("senhaLogin", senha);
    }

    @Given("eu possuo uma unidade de teste criada")
    public void eu_possuo_uma_unidade_de_teste_criada() {
        if (bearerToken == null) {
            que_eu_possuo_um_token_jwt_valido();
        }
        String body = """
        {"endereco":"Unidade Teste QA","tipo":"RESIDENCIAL","numeroHabitantes":2,"areaM2":50.0}
        """;
        Response r = RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Authorization", bearerToken)
                .body(body)
                .post("/api/unidades");
        Assertions.assertEquals(201, r.statusCode(), "Criacao da unidade de teste deve retornar 201");
        String id = String.valueOf(r.jsonPath().getLong("id"));
        ctx.put("unidadeId", id);
    }

    @Given("que eu possuo um token JWT invalido")
    public void que_eu_possuo_um_token_jwt_invalido() {
        bearerToken = "Bearer invalid.token.value";
    }

    @When("eu envio um POST para {string} com o corpo JSON valido:")
    public void eu_envio_um_post_para_com_o_corpo_json_valido(String path, String docString) {
        String body = applyTemplate(docString);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Authorization", bearerToken)
                .body(body)
                .post(applyTemplate(path));
    }

    @When("eu envio um POST nao autenticado para {string} com o corpo JSON:")
    public void eu_envio_um_post_nao_autenticado_para(String path, String docString) {
        String body = applyTemplate(docString);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(body)
                .post(applyTemplate(path));
    }

    @When("eu envio um POST publico para {string} com o corpo JSON:")
    public void eu_envio_um_post_publico_para(String path, String docString) {
        String body = applyTemplate(docString);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(body)
                .post(applyTemplate(path));
    }

    @When("eu realizo um registro valido e repito o mesmo registro")
    public void eu_realizo_registro_duplicado() {
        String email = "dup_" + UUID.randomUUID() + "@test.com";
        String body = """
        {"nome":"QA Dup","email":"%s","senha":"Senha@123"}
        """.formatted(email);
        Response r1 = RestAssured.given().contentType(ContentType.JSON)
                .body(body).post("/api/auth/register");
        Assertions.assertTrue(r1.statusCode() == 201 || r1.statusCode() == 200);
        lastResponse = RestAssured.given().contentType(ContentType.JSON)
                .body(body).post("/api/auth/register");
    }

    @When("eu envio um GET para {string}")
    public void eu_envio_um_get_para(String path) {
        lastResponse = RestAssured.given()
                .accept(ContentType.JSON)
                .get(applyTemplate(path));
    }

    @When("eu envio um GET protegido para {string} sem token")
    public void eu_envio_um_get_protegido_sem_token(String path) {
        lastResponse = RestAssured.given()
                .accept(ContentType.JSON)
                .get(applyTemplate(path));
    }

    @When("eu envio um PUT nao autenticado para {string}")
    public void eu_envio_um_put_nao_autenticado_para(String path) {
        lastResponse = RestAssured.given()
                .accept(ContentType.JSON)
                .put(applyTemplate(path));
    }

    @Then("a resposta deve ter status {int}")
    public void a_resposta_deve_ter_status(Integer status) {
        if (lastResponse == null) {
            Assertions.fail("Nenhuma resposta registrada");
        }
        lastResponse.then().statusCode(status);
    }

    @Then("a resposta deve ter status {int} ou {int}")
    public void a_resposta_deve_ter_status_ou(Integer s1, Integer s2) {
        if (lastResponse == null) {
            Assertions.fail("Nenhuma resposta registrada");
        }
        int code = lastResponse.statusCode();
        if (code != s1 && code != s2) {
            Assertions.fail("Status inesperado: " + code + " (esperado: " + s1 + " ou " + s2 + ")");
        }
    }

    @And("o corpo deve conter o campo {string}")
    public void o_corpo_deve_conter_o_campo(String field) {
        lastResponse.then().body(field, Matchers.notNullValue());
    }

    @And("o corpo deve conter a mensagem de erro de validacao")
    public void o_corpo_deve_conter_a_mensagem_de_erro_de_validacao() {
        lastResponse.then()
                .body("error", Matchers.equalTo("Validation Error"))
                .body("details", Matchers.notNullValue());
    }

        @And("o corpo deve obedecer ao schema {string}")
        public void o_corpo_deve_obedecer_ao_schema(String schemaPath) {
            lastResponse.then().assertThat().body(matchesJsonSchemaInClasspath(schemaPath));
        }
    }
