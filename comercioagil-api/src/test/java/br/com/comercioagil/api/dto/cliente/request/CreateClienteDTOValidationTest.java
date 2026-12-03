package br.com.comercioagil.api.dto.cliente.request;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.comercioagil.api.model.enums.ClientType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateClienteDTOValidationTest {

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
        assertThat(validar(criar(ClientType.PESSOA_FISICA, CPF_VALIDO, "62999990000", "74000000", "GO")))
                .isEmpty();
    }

    @Test
    void deveAceitarPessoaJuridicaComCnpjValido() {
        assertThat(validar(criar(ClientType.PESSOA_JURIDICA, CNPJ_VALIDO, "6232221100", "74000000", "SP")))
                .isEmpty();
    }

    @Test
    void deveRejeitarCpfInvalidoParaPessoaFisica() {
        assertThat(validar(criar(ClientType.PESSOA_FISICA, "52998224700", "62999990000", "74000000", "GO")))
                .containsExactly("cpf");
    }

    @Test
    void deveRejeitarCnpjInformadoParaPessoaFisica() {
        assertThat(validar(criar(ClientType.PESSOA_FISICA, CNPJ_VALIDO, "62999990000", "74000000", "GO")))
                .containsExactly("cpf");
    }

    @Test
    void deveRejeitarCpfInformadoParaPessoaJuridica() {
        assertThat(validar(criar(ClientType.PESSOA_JURIDICA, CPF_VALIDO, "62999990000", "74000000", "GO")))
                .containsExactly("cnpj");
    }

    @Test
    void deveRejeitarUfInvalida() {
        assertThat(validar(criar(ClientType.PESSOA_FISICA, CPF_VALIDO, "62999990000", "74000000", "XX")))
                .containsExactly("uf");
    }

    @Test
    void deveRejeitarDocumentoTelefoneECepComPontuacao() {
        assertThat(validar(criar(ClientType.PESSOA_FISICA, "529.982.247-25", "(62) 99999-0000", "74000-000", "GO")))
                .contains("documento", "telefone", "cep");
    }

    private Set<String> validar(CreateClienteDTO dto) {
        Set<ConstraintViolation<CreateClienteDTO>> violacoes = validator.validate(dto);
        return violacoes.stream()
                .map(violacao -> violacao.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private CreateClienteDTO criar(ClientType tipo, String documento, String telefone, String cep, String uf) {
        return new CreateClienteDTO(
                "Cliente Teste", tipo, documento, "cliente@teste.com", telefone, cep, null, null, null, null, null, uf);
    }
}
