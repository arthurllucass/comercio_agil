package br.com.comercioagil.api.dto.servico.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateServicoDTOValidationTest {

    private static final String NOME_VALIDO = "Formatação de notebook";
    private static final String DESCRICAO_VALIDA = "Formatação com backup e instalação de drivers";
    private static final BigDecimal PRECO_VALIDO = new BigDecimal("150.00");
    private static final Long CATEGORIA_ID = 1L;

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
    void deveAceitarServicoValido() {
        assertThat(validar(criar(NOME_VALIDO, DESCRICAO_VALIDA, PRECO_VALIDO, CATEGORIA_ID)))
                .isEmpty();
    }

    @Test
    void deveAceitarDescricaoNula() {
        assertThat(validar(criar(NOME_VALIDO, null, PRECO_VALIDO, CATEGORIA_ID)))
                .isEmpty();
    }

    @Test
    void deveRejeitarNomeVazio() {
        assertThat(validar(criar("", DESCRICAO_VALIDA, PRECO_VALIDO, CATEGORIA_ID)))
                .containsExactly("nome");
    }

    @Test
    void deveRejeitarNomeSomenteComEspacos() {
        assertThat(validar(criar("   ", DESCRICAO_VALIDA, PRECO_VALIDO, CATEGORIA_ID)))
                .containsExactly("nome");
    }

    @Test
    void deveRejeitarNomeComMaisDe100Caracteres() {
        assertThat(validar(criar("a".repeat(101), DESCRICAO_VALIDA, PRECO_VALIDO, CATEGORIA_ID)))
                .containsExactly("nome");
    }

    @Test
    void deveRejeitarDescricaoComMaisDe255Caracteres() {
        assertThat(validar(criar(NOME_VALIDO, "a".repeat(256), PRECO_VALIDO, CATEGORIA_ID)))
                .containsExactly("descricao");
    }

    @Test
    void deveRejeitarPrecoNulo() {
        assertThat(validar(criar(NOME_VALIDO, DESCRICAO_VALIDA, null, CATEGORIA_ID)))
                .containsExactly("preco");
    }

    @Test
    void deveRejeitarPrecoNegativo() {
        assertThat(validar(criar(NOME_VALIDO, DESCRICAO_VALIDA, new BigDecimal("-0.01"), CATEGORIA_ID)))
                .containsExactly("preco");
    }

    @Test
    void deveAceitarPrecoZero() {
        assertThat(validar(criar(NOME_VALIDO, DESCRICAO_VALIDA, BigDecimal.ZERO, CATEGORIA_ID)))
                .isEmpty();
    }

    @Test
    void deveRejeitarPrecoComTresCasasDecimais() {
        assertThat(validar(criar(NOME_VALIDO, DESCRICAO_VALIDA, new BigDecimal("10.999"), CATEGORIA_ID)))
                .containsExactly("preco");
    }

    @Test
    void deveRejeitarPrecoComMaisDe10DigitosInteiros() {
        assertThat(validar(criar(NOME_VALIDO, DESCRICAO_VALIDA, new BigDecimal("12345678901.00"), CATEGORIA_ID)))
                .containsExactly("preco");
    }

    @Test
    void deveRejeitarCategoriaNula() {
        assertThat(validar(criar(NOME_VALIDO, DESCRICAO_VALIDA, PRECO_VALIDO, null)))
                .containsExactly("categoriaId");
    }

    private Set<String> validar(CreateServicoDTO dto) {
        Set<ConstraintViolation<CreateServicoDTO>> violacoes = validator.validate(dto);
        return violacoes.stream()
                .map(violacao -> violacao.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private CreateServicoDTO criar(String nome, String descricao, BigDecimal preco, Long categoriaId) {
        return new CreateServicoDTO(nome, descricao, preco, categoriaId);
    }
}
