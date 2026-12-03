package br.com.comercioagil.api.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.comercioagil.api.dto.servico.request.CreateServicoDTO;
import br.com.comercioagil.api.dto.servico.request.UpdateServicoDTO;
import br.com.comercioagil.api.dto.servico.response.ServicoResponseDTO;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Servico;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class ServicoMapperTest {

    private final ServicoMapper mapper = Mappers.getMapper(ServicoMapper.class);

    @Test
    void toEntityDeveCopiarCamposSemDefinirIdNemCategoria() {
        CreateServicoDTO dto =
                new CreateServicoDTO("Formatação", "Formatação com backup", new BigDecimal("150.00"), 3L);

        Servico servico = mapper.toEntity(dto);

        assertThat(servico.getId()).isNull();
        assertThat(servico.getNome()).isEqualTo("Formatação");
        assertThat(servico.getDescricao()).isEqualTo("Formatação com backup");
        assertThat(servico.getPreco()).isEqualByComparingTo("150.00");
        assertThat(servico.getCategoria()).isNull();
        assertThat(servico.getStatus()).isEqualTo(Status.ATIVO);
        assertThat(servico.getDataCriacao()).isNull();
    }

    @Test
    void updateEntityDeveAtualizarCamposEPreservarIdDataCriacaoECategoria() {
        Categoria categoria = criarCategoria(3L, "Manutenção");
        LocalDateTime dataCriacao = LocalDateTime.of(2026, 12, 1, 10, 30);
        Servico servico = criarServico(10L, categoria, dataCriacao);
        UpdateServicoDTO dto = new UpdateServicoDTO(
                "Limpeza interna", "Limpeza e troca de pasta térmica", new BigDecimal("90.50"), 99L, Status.INATIVO);

        mapper.updateEntity(dto, servico);

        assertThat(servico.getNome()).isEqualTo("Limpeza interna");
        assertThat(servico.getDescricao()).isEqualTo("Limpeza e troca de pasta térmica");
        assertThat(servico.getPreco()).isEqualByComparingTo("90.50");
        assertThat(servico.getStatus()).isEqualTo(Status.INATIVO);
        assertThat(servico.getId()).isEqualTo(10L);
        assertThat(servico.getDataCriacao()).isEqualTo(dataCriacao);
        assertThat(servico.getCategoria()).isSameAs(categoria);
    }

    @Test
    void toResponseDTODevePreencherIdENomeDaCategoria() {
        LocalDateTime dataCriacao = LocalDateTime.of(2026, 12, 1, 10, 30);
        Servico servico = criarServico(10L, criarCategoria(3L, "Manutenção"), dataCriacao);

        ServicoResponseDTO resposta = mapper.toResponseDTO(servico);

        assertThat(resposta.id()).isEqualTo(10L);
        assertThat(resposta.nome()).isEqualTo("Formatação");
        assertThat(resposta.descricao()).isEqualTo("Formatação com backup");
        assertThat(resposta.preco()).isEqualByComparingTo("150.00");
        assertThat(resposta.categoriaId()).isEqualTo(3L);
        assertThat(resposta.categoriaNome()).isEqualTo("Manutenção");
        assertThat(resposta.status()).isEqualTo(Status.ATIVO);
        assertThat(resposta.dataCriacao()).isEqualTo(dataCriacao);
    }

    private Categoria criarCategoria(Long id, String nome) {
        Categoria categoria = new Categoria(nome, null, CategoryType.SERVICO);
        categoria.setId(id);
        return categoria;
    }

    private Servico criarServico(Long id, Categoria categoria, LocalDateTime dataCriacao) {
        Servico servico = new Servico();
        servico.setId(id);
        servico.setNome("Formatação");
        servico.setDescricao("Formatação com backup");
        servico.setPreco(new BigDecimal("150.00"));
        servico.setCategoria(categoria);
        servico.setDataCriacao(dataCriacao);
        return servico;
    }
}
