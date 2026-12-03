package br.com.comercioagil.api.dto.fornecedor.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateFornecedorDTOValidationTest {

    private static final String RAZAO_SOCIAL = "Distribuidora Teste de Informática Ltda";
    private static final String CNPJ_VALIDO = "11222333000181";
    private static final String TELEFONE = "6232221100";
    private static final String CEP = "74000000";

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void iniciarValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void fecharValidator() {
        factory.close();
    }

    @Test
    void deveAceitarFornecedorCompleto() {
        assertThat(validar(completo())).isEmpty();
    }

    @Test
    void deveAceitarSomenteOsCamposObrigatorios() {
        assertThat(validar(new CreateFornecedorDTO(
                        RAZAO_SOCIAL, CNPJ_VALIDO, null, TELEFONE, null, null, null, null, null, null, null)))
                .isEmpty();
    }

    @Test
    void deveRejeitarCamposObrigatoriosAusentes() {
        assertThat(validar(new CreateFornecedorDTO(null, null, null, null, null, null, null, null, null, null, null)))
                .containsExactlyInAnyOrder("razaoSocial", "cnpj", "telefone");
    }

    @Test
    void deveRejeitarRazaoSocialSomenteComEspacos() {
        assertThat(validar(criar("   ", CNPJ_VALIDO, TELEFONE, CEP, "GO"))).containsExactly("razaoSocial");
    }

    @Test
    void deveRejeitarCnpjComDigitoVerificadorErrado() {
        Map<String, String> erros = mensagens(criar(RAZAO_SOCIAL, "11222333000100", TELEFONE, CEP, "GO"));

        assertThat(erros).containsExactly(Map.entry("cnpj", "CNPJ inválido"));
    }

    @Test
    void deveRejeitarCnpjComDigitosRepetidos() {
        assertThat(validar(criar(RAZAO_SOCIAL, "11111111111111", TELEFONE, CEP, "GO")))
                .containsExactly("cnpj");
    }

    @Test
    void deveRejeitarCnpjTelefoneECepComPontuacao() {
        assertThat(validar(criar(RAZAO_SOCIAL, "11.222.333/0001-81", "(62) 3222-1100", "74000-000", "GO")))
                .containsExactlyInAnyOrder("cnpj", "telefone", "cep");
    }

    @Test
    void deveRejeitarCnpjComQuantidadeErradaDeDigitos() {
        assertThat(validar(criar(RAZAO_SOCIAL, "1122233300018", TELEFONE, CEP, "GO")))
                .containsExactly("cnpj");
    }

    @Test
    void deveRejeitarTelefoneComQuantidadeErradaDeDigitos() {
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, "623222110", CEP, "GO")))
                .containsExactly("telefone");
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, "629999900001", CEP, "GO")))
                .containsExactly("telefone");
    }

    @Test
    void deveAceitarTelefoneCelularCom11Digitos() {
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, "62999990000", CEP, "GO")))
                .isEmpty();
    }

    @Test
    void deveRejeitarCepVazioOuComQuantidadeErradaDeDigitos() {
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, "", "GO")))
                .containsExactly("cep");
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, "7400000", "GO")))
                .containsExactly("cep");
    }

    @Test
    void deveRejeitarUfInexistenteOuMinuscula() {
        assertThat(mensagens(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, CEP, "XX")))
                .containsExactly(Map.entry("uf", "UF inválida"));
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, CEP, "go")))
                .containsExactly("uf");
    }

    @Test
    void deveRejeitarEmailInvalido() {
        assertThat(validar(new CreateFornecedorDTO(
                        RAZAO_SOCIAL,
                        CNPJ_VALIDO,
                        "email-invalido",
                        TELEFONE,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null)))
                .containsExactly("email");
    }

    @Test
    void deveRejeitarCamposAcimaDoTamanhoMaximo() {
        CreateFornecedorDTO dto = new CreateFornecedorDTO(
                "a".repeat(151),
                CNPJ_VALIDO,
                "a".repeat(140) + "@teste.com.br",
                TELEFONE,
                CEP,
                "a".repeat(151),
                "1".repeat(11),
                "a".repeat(101),
                "a".repeat(101),
                "a".repeat(101),
                "GO");

        assertThat(validar(dto))
                .containsExactlyInAnyOrder(
                        "razaoSocial", "email", "logradouro", "numero", "complemento", "bairro", "cidade");
    }

    @Test
    void deveAceitarCamposNoTamanhoMaximo() {
        CreateFornecedorDTO dto = new CreateFornecedorDTO(
                "a".repeat(150),
                CNPJ_VALIDO,
                null,
                TELEFONE,
                CEP,
                "a".repeat(150),
                "1".repeat(10),
                "a".repeat(100),
                "a".repeat(100),
                "a".repeat(100),
                "GO");

        assertThat(validar(dto)).isEmpty();
    }

    private Set<String> validar(CreateFornecedorDTO dto) {
        return violacoes(dto).stream()
                .map(violacao -> violacao.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private Map<String, String> mensagens(CreateFornecedorDTO dto) {
        return violacoes(dto).stream()
                .collect(Collectors.toMap(
                        violacao -> violacao.getPropertyPath().toString(), ConstraintViolation::getMessage));
    }

    private Set<ConstraintViolation<CreateFornecedorDTO>> violacoes(CreateFornecedorDTO dto) {
        return validator.validate(dto);
    }

    private CreateFornecedorDTO completo() {
        return new CreateFornecedorDTO(
                RAZAO_SOCIAL,
                CNPJ_VALIDO,
                "contato@fornecedor.test",
                TELEFONE,
                CEP,
                "Rua Teste",
                "100",
                "Sala 2",
                "Setor Central",
                "Goiânia",
                "GO");
    }

    private CreateFornecedorDTO criar(String razaoSocial, String cnpj, String telefone, String cep, String uf) {
        return new CreateFornecedorDTO(
                razaoSocial, cnpj, "contato@fornecedor.test", telefone, cep, null, null, null, null, null, uf);
    }
}
