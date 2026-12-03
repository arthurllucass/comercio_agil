package br.com.comercioagil.api.dto.fornecedor.request;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.comercioagil.api.model.enums.Status;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class UpdateFornecedorDTOValidationTest {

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
    void deveAceitarFornecedorValido() {
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, CEP, "GO", Status.ATIVO)))
                .isEmpty();
    }

    @Test
    void deveAceitarInativacao() {
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, CEP, "GO", Status.INATIVO)))
                .isEmpty();
    }

    @Test
    void deveAceitarCepEUfNulos() {
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, null, null, Status.ATIVO)))
                .isEmpty();
    }

    @Test
    void deveRejeitarStatusNulo() {
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, CEP, "GO", null)))
                .containsExactly("status");
    }

    @Test
    void deveRejeitarCamposObrigatoriosAusentes() {
        assertThat(validar(new UpdateFornecedorDTO(
                        null, null, null, null, null, null, null, null, null, null, null, null)))
                .containsExactlyInAnyOrder("razaoSocial", "cnpj", "telefone", "status");
    }

    @Test
    void deveRejeitarCnpjInvalido() {
        assertThat(validar(criar(RAZAO_SOCIAL, "11222333000100", TELEFONE, CEP, "GO", Status.ATIVO)))
                .containsExactly("cnpj");
    }

    @Test
    void deveRejeitarCnpjTelefoneECepComPontuacao() {
        assertThat(validar(
                        criar(RAZAO_SOCIAL, "11.222.333/0001-81", "(62) 3222-1100", "74000-000", "GO", Status.ATIVO)))
                .containsExactlyInAnyOrder("cnpj", "telefone", "cep");
    }

    @Test
    void deveRejeitarUfInvalida() {
        assertThat(validar(criar(RAZAO_SOCIAL, CNPJ_VALIDO, TELEFONE, CEP, "XX", Status.ATIVO)))
                .containsExactly("uf");
    }

    @Test
    void deveRejeitarRazaoSocialComMaisDe150Caracteres() {
        assertThat(validar(criar("a".repeat(151), CNPJ_VALIDO, TELEFONE, CEP, "GO", Status.ATIVO)))
                .containsExactly("razaoSocial");
    }

    @Test
    void deveRejeitarEnderecoAcimaDoTamanhoMaximo() {
        UpdateFornecedorDTO dto = new UpdateFornecedorDTO(
                RAZAO_SOCIAL,
                CNPJ_VALIDO,
                null,
                TELEFONE,
                CEP,
                "a".repeat(151),
                "1".repeat(11),
                "a".repeat(101),
                "a".repeat(101),
                "a".repeat(101),
                "GO",
                Status.ATIVO);

        assertThat(validar(dto)).containsExactlyInAnyOrder("logradouro", "numero", "complemento", "bairro", "cidade");
    }

    private Set<String> validar(UpdateFornecedorDTO dto) {
        Set<ConstraintViolation<UpdateFornecedorDTO>> violacoes = validator.validate(dto);
        return violacoes.stream()
                .map(violacao -> violacao.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private UpdateFornecedorDTO criar(
            String razaoSocial, String cnpj, String telefone, String cep, String uf, Status status) {
        return new UpdateFornecedorDTO(
                razaoSocial, cnpj, "contato@fornecedor.test", telefone, cep, null, null, null, null, null, uf, status);
    }
}
