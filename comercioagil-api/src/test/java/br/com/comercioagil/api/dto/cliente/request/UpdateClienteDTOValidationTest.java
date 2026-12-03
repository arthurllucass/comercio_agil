package br.com.comercioagil.api.dto.cliente.request;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.comercioagil.api.model.enums.ClientType;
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

class UpdateClienteDTOValidationTest {

    private static final String CPF_VALIDO = "52998224725";
    private static final String CNPJ_VALIDO = "11222333000181";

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
    void deveAceitarPessoaFisicaComCpfValido() {
        assertThat(validar(criar(ClientType.PESSOA_FISICA, CPF_VALIDO, "62999990000", "74000000", "GO", Status.ATIVO)))
                .isEmpty();
    }

    @Test
    void deveAceitarPessoaJuridicaComCnpjValido() {
        assertThat(validar(
                        criar(ClientType.PESSOA_JURIDICA, CNPJ_VALIDO, "6232221100", "74000000", "SP", Status.INATIVO)))
                .isEmpty();
    }

    @Test
    void deveRejeitarCpfInvalidoParaPessoaFisica() {
        assertThat(validar(
                        criar(ClientType.PESSOA_FISICA, "52998224700", "62999990000", "74000000", "GO", Status.ATIVO)))
                .containsExactly("cpf");
    }

    @Test
    void deveRejeitarCnpjInformadoParaPessoaFisica() {
        assertThat(validar(criar(ClientType.PESSOA_FISICA, CNPJ_VALIDO, "62999990000", "74000000", "GO", Status.ATIVO)))
                .containsExactly("cpf");
    }

    @Test
    void deveRejeitarCpfInformadoParaPessoaJuridica() {
        assertThat(validar(
                        criar(ClientType.PESSOA_JURIDICA, CPF_VALIDO, "62999990000", "74000000", "GO", Status.ATIVO)))
                .containsExactly("cnpj");
    }

    @Test
    void deveRejeitarUfInvalida() {
        assertThat(validar(criar(ClientType.PESSOA_FISICA, CPF_VALIDO, "62999990000", "74000000", "XX", Status.ATIVO)))
                .containsExactly("uf");
    }

    @Test
    void deveRejeitarDocumentoTelefoneECepComPontuacao() {
        assertThat(validar(criar(
                        ClientType.PESSOA_FISICA,
                        "529.982.247-25",
                        "(62) 99999-0000",
                        "74000-000",
                        "GO",
                        Status.ATIVO)))
                .contains("documento", "telefone", "cep");
    }

    @Test
    void deveExigirStatus() {
        assertThat(validar(criar(ClientType.PESSOA_FISICA, CPF_VALIDO, "62999990000", "74000000", "GO", null)))
                .containsExactly("status");
    }

    private Set<String> validar(UpdateClienteDTO dto) {
        Set<ConstraintViolation<UpdateClienteDTO>> violacoes = validator.validate(dto);
        return violacoes.stream()
                .map(violacao -> violacao.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private UpdateClienteDTO criar(
            ClientType tipo, String documento, String telefone, String cep, String uf, Status status) {
        return new UpdateClienteDTO(
                "Cliente Teste",
                tipo,
                documento,
                "cliente@teste.com",
                telefone,
                cep,
                null,
                null,
                null,
                null,
                null,
                uf,
                status);
    }
}
