package br.com.comercioagil.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.comercioagil.api.config.security.TokenConfig;
import br.com.comercioagil.api.dto.servico.filter.ServicoFilterDTO;
import br.com.comercioagil.api.dto.servico.request.CreateServicoDTO;
import br.com.comercioagil.api.dto.servico.request.UpdateServicoDTO;
import br.com.comercioagil.api.dto.servico.response.ServicoResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.UsuarioRepository;
import br.com.comercioagil.api.service.ServicoService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ServicoController.class)
@Import(ServicoControllerTest.MethodSecurityTestConfig.class)
@WithMockUser(roles = "OPERADOR")
class ServicoControllerTest {

    private static final String URL = "/api/servicos";

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityTestConfig {}

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServicoService servicoService;

    @MockitoBean
    private TokenConfig tokenConfig;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void deveCadastrarServicoERetornarLocation() throws Exception {
        when(servicoService.create(any(CreateServicoDTO.class))).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCadastro()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith(URL + "/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Formatação"))
                .andExpect(jsonPath("$.preco").value(150.00))
                .andExpect(jsonPath("$.categoriaId").value(3))
                .andExpect(jsonPath("$.categoriaNome").value("Manutenção"))
                .andExpect(jsonPath("$.status").value("ATIVO"));

        ArgumentCaptor<CreateServicoDTO> dto = ArgumentCaptor.forClass(CreateServicoDTO.class);
        verify(servicoService).create(dto.capture());
        assertThat(dto.getValue().preco()).isEqualByComparingTo("150.00");
        assertThat(dto.getValue().categoriaId()).isEqualTo(3L);
    }

    @Test
    void deveRetornar400ComCamposObrigatoriosAusentes() throws Exception {
        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Dados inválidos"))
                .andExpect(jsonPath("$.message").value("Verifique os campos informados"))
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("nome", "preco", "categoriaId")));

        verify(servicoService, never()).create(any());
    }

    @Test
    void deveRetornar400ComPrecoNegativo() throws Exception {
        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Formatação", "preco": -1.00, "categoriaId": 3}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("preco"))
                .andExpect(jsonPath("$.errors[0].message").value("O preço não pode ser negativo"));

        verify(servicoService, never()).create(any());
    }

    @Test
    void deveRetornar400ComJsonMalFormado() throws Exception {
        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Formatação\", "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Corpo da requisição inválido"))
                .andExpect(jsonPath("$.message").value("Verifique o formato dos dados enviados"));
    }

    @Test
    void deveRetornar400QuandoCategoriaNaoEDoTipoServico() throws Exception {
        when(servicoService.create(any(CreateServicoDTO.class)))
                .thenThrow(new BusinessException("A categoria informada não é do tipo Serviço"));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCadastro()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("A categoria informada não é do tipo Serviço"))
                .andExpect(jsonPath("$.message").value("Operação não permitida"));
    }

    @Test
    void deveRetornar404QuandoCategoriaNaoExiste() throws Exception {
        when(servicoService.create(any(CreateServicoDTO.class)))
                .thenThrow(new ResourceNotFoundException("Categoria não encontrada"));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCadastro()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Categoria não encontrada"))
                .andExpect(jsonPath("$.message").value("Não encontrado"));
    }

    @Test
    void deveListarComPaginacaoPadraoOrdenadaPorNome() throws Exception {
        when(servicoService.findAll(any(ServicoFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resposta(1L, Status.ATIVO)), PageRequest.of(0, 10), 1));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].categoriaNome").value("Manutenção"))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(servicoService).findAll(any(ServicoFilterDTO.class), pageable.capture());
        assertThat(pageable.getValue().getPageSize()).isEqualTo(10);
        assertThat(pageable.getValue().getSort()).isEqualTo(Sort.by("nome"));
    }

    @Test
    void deveLimitarTamanhoDaPaginaA100() throws Exception {
        when(servicoService.findAll(any(ServicoFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get(URL).param("size", "500")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(servicoService).findAll(any(ServicoFilterDTO.class), pageable.capture());
        assertThat(pageable.getValue().getPageSize()).isEqualTo(100);
    }

    @Test
    void deveRepassarFiltrosRecebidosPorQueryParams() throws Exception {
        when(servicoService.findAll(any(ServicoFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get(URL).param("nome", "formatação")
                        .param("categoriaId", "3")
                        .param("status", "INATIVO"))
                .andExpect(status().isOk());

        verify(servicoService).findAll(eq(new ServicoFilterDTO("formatação", 3L, Status.INATIVO)), any());
    }

    @Test
    void deveRetornar400QuandoStatusDoFiltroForInvalido() throws Exception {
        mockMvc.perform(get(URL).param("status", "XYZ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("status"))
                .andExpect(jsonPath("$.errors[0].message").value("Valor inválido"));

        verify(servicoService, never()).findAll(any(), any());
    }

    @Test
    void deveBuscarPorId() throws Exception {
        when(servicoService.findById(1L)).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.descricao").value("Formatação com backup"));
    }

    @Test
    void deveRetornar404QuandoServicoNaoExiste() throws Exception {
        when(servicoService.findById(99L)).thenThrow(new ResourceNotFoundException("Serviço não encontrado"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Serviço não encontrado"))
                .andExpect(jsonPath("$.path").value(URL + "/99"));
    }

    @Test
    void deveRetornar400QuandoIdNaoENumerico() throws Exception {
        mockMvc.perform(get(URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parâmetro inválido"));
    }

    @Test
    void deveEditarEInativarServico() throws Exception {
        when(servicoService.update(eq(1L), any(UpdateServicoDTO.class))).thenReturn(resposta(1L, Status.INATIVO));

        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("INATIVO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));

        ArgumentCaptor<UpdateServicoDTO> dto = ArgumentCaptor.forClass(UpdateServicoDTO.class);
        verify(servicoService).update(eq(1L), dto.capture());
        assertThat(dto.getValue().status()).isEqualTo(Status.INATIVO);
    }

    @Test
    void deveReativarServico() throws Exception {
        when(servicoService.update(eq(1L), any(UpdateServicoDTO.class))).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("ATIVO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"));

        ArgumentCaptor<UpdateServicoDTO> dto = ArgumentCaptor.forClass(UpdateServicoDTO.class);
        verify(servicoService).update(eq(1L), dto.capture());
        assertThat(dto.getValue().status()).isEqualTo(Status.ATIVO);
    }

    @Test
    void deveRetornar400NaEdicaoSemStatus() throws Exception {
        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Formatação", "preco": 150.00, "categoriaId": 3}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("status"));

        verify(servicoService, never()).update(any(), any());
    }

    @Test
    void deveRetornar400NaEdicaoComStatusInvalido() throws Exception {
        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("XYZ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Corpo da requisição inválido"));

        verify(servicoService, never()).update(any(), any());
    }

    @Test
    void operadorNaoDeveExcluir() throws Exception {
        mockMvc.perform(delete(URL + "/1").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Acesso negado"))
                .andExpect(jsonPath("$.message").value("Seu perfil não tem permissão para esta operação"));

        verify(servicoService, never()).delete(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDeveExcluir() throws Exception {
        mockMvc.perform(delete(URL + "/1").with(csrf())).andExpect(status().isNoContent());

        verify(servicoService).delete(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar409AoExcluirServicoVinculado() throws Exception {
        doThrow(new ResourceInUseException(
                        "Serviço possui registros vinculados e não pode ser excluído. Inative o serviço"))
                .when(servicoService)
                .delete(1L);

        mockMvc.perform(delete(URL + "/1").with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Serviço possui registros vinculados e não pode ser excluído. Inative o serviço"))
                .andExpect(jsonPath("$.message").value("Registro vinculado a outras operações"));
    }

    @Test
    @WithAnonymousUser
    void deveRetornar401SemAutenticacao() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());

        verify(servicoService, never()).findAll(any(), any());
    }

    private ServicoResponseDTO resposta(Long id, Status status) {
        return new ServicoResponseDTO(
                id,
                "Formatação",
                "Formatação com backup",
                new BigDecimal("150.00"),
                3L,
                "Manutenção",
                status,
                LocalDateTime.of(2026, 12, 1, 10, 30));
    }

    private String corpoCadastro() {
        return """
                {"nome": "Formatação", "descricao": "Formatação com backup", "preco": 150.00, "categoriaId": 3}
                """;
    }

    private String corpoEdicao(String status) {
        return """
                {"nome": "Formatação", "descricao": "Formatação com backup", "preco": 150.00, "categoriaId": 3,
                 "status": "%s"}
                """.formatted(status);
    }
}
