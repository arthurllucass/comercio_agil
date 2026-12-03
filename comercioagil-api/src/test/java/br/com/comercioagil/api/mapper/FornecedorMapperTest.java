package br.com.comercioagil.api.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.comercioagil.api.dto.fornecedor.request.CreateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.request.UpdateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.response.FornecedorResponseDTO;
import br.com.comercioagil.api.model.entity.Fornecedor;
import br.com.comercioagil.api.model.enums.Status;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class FornecedorMapperTest {

    private final FornecedorMapper mapper = Mappers.getMapper(FornecedorMapper.class);

    @Test
    void toEntityDeveCopiarCamposSemDefinirIdNemDataDeCriacao() {
        CreateFornecedorDTO dto = new CreateFornecedorDTO(
                "Distribuidora Teste Ltda",
                "11222333000181",
                "contato@fornecedor.test",
                "6232221100",
                "74000000",
                "Rua Teste",
                "100",
                "Sala 2",
                "Setor Central",
                "Goiânia",
                "GO");

        Fornecedor fornecedor = mapper.toEntity(dto);

        assertThat(fornecedor.getId()).isNull();
        assertThat(fornecedor.getRazaoSocial()).isEqualTo("Distribuidora Teste Ltda");
        assertThat(fornecedor.getCnpj()).isEqualTo("11222333000181");
        assertThat(fornecedor.getEmail()).isEqualTo("contato@fornecedor.test");
        assertThat(fornecedor.getTelefone()).isEqualTo("6232221100");
        assertThat(fornecedor.getCep()).isEqualTo("74000000");
        assertThat(fornecedor.getLogradouro()).isEqualTo("Rua Teste");
        assertThat(fornecedor.getNumero()).isEqualTo("100");
        assertThat(fornecedor.getComplemento()).isEqualTo("Sala 2");
        assertThat(fornecedor.getBairro()).isEqualTo("Setor Central");
        assertThat(fornecedor.getCidade()).isEqualTo("Goiânia");
        assertThat(fornecedor.getUf()).isEqualTo("GO");
        assertThat(fornecedor.getStatus()).isEqualTo(Status.ATIVO);
        assertThat(fornecedor.getDataCriacao()).isNull();
    }

    @Test
    void updateEntityDeveSubstituirCamposEPreservarIdEDataDeCriacao() {
        LocalDateTime dataCriacao = LocalDateTime.of(2026, 12, 1, 10, 30);
        Fornecedor fornecedor = criarFornecedor(10L, dataCriacao);
        UpdateFornecedorDTO dto = new UpdateFornecedorDTO(
                "Atacado Teste S.A.",
                "11444777000161",
                null,
                "11988887777",
                null,
                null,
                null,
                null,
                null,
                "São Paulo",
                "SP",
                Status.INATIVO);

        mapper.updateEntity(dto, fornecedor);

        assertThat(fornecedor.getId()).isEqualTo(10L);
        assertThat(fornecedor.getDataCriacao()).isEqualTo(dataCriacao);
        assertThat(fornecedor.getRazaoSocial()).isEqualTo("Atacado Teste S.A.");
        assertThat(fornecedor.getCnpj()).isEqualTo("11444777000161");
        assertThat(fornecedor.getTelefone()).isEqualTo("11988887777");
        assertThat(fornecedor.getCidade()).isEqualTo("São Paulo");
        assertThat(fornecedor.getUf()).isEqualTo("SP");
        assertThat(fornecedor.getStatus()).isEqualTo(Status.INATIVO);
        assertThat(fornecedor.getEmail()).isNull();
        assertThat(fornecedor.getCep()).isNull();
        assertThat(fornecedor.getLogradouro()).isNull();
    }

    @Test
    void toResponseDTODeveCopiarTodosOsCampos() {
        LocalDateTime dataCriacao = LocalDateTime.of(2026, 12, 1, 10, 30);

        FornecedorResponseDTO resposta = mapper.toResponseDTO(criarFornecedor(10L, dataCriacao));

        assertThat(resposta)
                .isEqualTo(new FornecedorResponseDTO(
                        10L,
                        "Distribuidora Teste Ltda",
                        "11222333000181",
                        "contato@fornecedor.test",
                        "6232221100",
                        "74000000",
                        "Rua Teste",
                        "100",
                        "Sala 2",
                        "Setor Central",
                        "Goiânia",
                        "GO",
                        Status.ATIVO,
                        dataCriacao));
    }

    private Fornecedor criarFornecedor(Long id, LocalDateTime dataCriacao) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        fornecedor.setRazaoSocial("Distribuidora Teste Ltda");
        fornecedor.setCnpj("11222333000181");
        fornecedor.setEmail("contato@fornecedor.test");
        fornecedor.setTelefone("6232221100");
        fornecedor.setCep("74000000");
        fornecedor.setLogradouro("Rua Teste");
        fornecedor.setNumero("100");
        fornecedor.setComplemento("Sala 2");
        fornecedor.setBairro("Setor Central");
        fornecedor.setCidade("Goiânia");
        fornecedor.setUf("GO");
        fornecedor.setDataCriacao(dataCriacao);
        return fornecedor;
    }
}
