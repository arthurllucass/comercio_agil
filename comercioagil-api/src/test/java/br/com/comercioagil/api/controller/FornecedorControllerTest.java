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
import br.com.comercioagil.api.dto.fornecedor.filter.FornecedorFilterDTO;
import br.com.comercioagil.api.dto.fornecedor.request.CreateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.request.UpdateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.response.FornecedorResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.UsuarioRepository;
import br.com.comercioagil.api.service.FornecedorService;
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

@WebMvcTest(FornecedorController.class)
@Import(FornecedorControllerTest.MethodSecurityTestConfig.class)
@WithMockUser(roles = "OPERADOR")
class FornecedorControllerTest {

    private static final String URL = "/api/fornecedores";
    private static final String CNPJ = "11222333000181";

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityTestConfig {}

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FornecedorService fornecedorService;

    @MockitoBean
    private TokenConfig tokenConfig;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void deveCadastrarFornecedorERetornarLocation() throws Exception {
        when(fornecedorService.create(any(CreateFornecedorDTO.class))).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCadastro()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith(URL + "/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.razaoSocial").value("Distribuidora Teste Ltda"))
                .andExpect(jsonPath("$.cnpj").value(CNPJ))
                .andExpect(jsonPath("$.uf").value("GO"))
                .andExpect(jsonPath("$.status").value("ATIVO"));

        ArgumentCaptor<CreateFornecedorDTO> dto = ArgumentCaptor.forClass(CreateFornecedorDTO.class);
        verify(fornecedorService).create(dto.capture());
        assertThat(dto.getValue().cnpj()).isEqualTo(CNPJ);
        assertThat(dto.getValue().cidade()).isEqualTo("Goiânia");
    }

    @Test
    void deveCadastrarSomenteComCamposObrigatorios() throws Exception {
        when(fornecedorService.create(any(CreateFornecedorDTO.class))).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"razaoSocial": "Distribuidora Teste Ltda", "cnpj": "%s", "telefone": "6232221100"}
                                """.formatted(CNPJ)))
                .andExpect(status().isCreated());

        ArgumentCaptor<CreateFornecedorDTO> dto = ArgumentCaptor.forClass(CreateFornecedorDTO.class);
        verify(fornecedorService).create(dto.capture());
        assertThat(dto.getValue().cep()).isNull();
        assertThat(dto.getValue().uf()).isNull();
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
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("razaoSocial", "cnpj", "telefone")));

        verify(fornecedorService, never()).create(any());
    }

    @Test
    void deveRetornar400ComCnpjInvalido() throws Exception {
        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"razaoSocial": "Distribuidora Teste Ltda", "cnpj": "11222333000100",
                                 "telefone": "6232221100"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("cnpj"))
                .andExpect(jsonPath("$.errors[0].message").value("CNPJ inválido"));

        verify(fornecedorService, never()).create(any());
    }

    @Test
    void deveRetornar400ComDadosComPontuacaoEUfInvalida() throws Exception {
        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"razaoSocial": "Distribuidora Teste Ltda", "cnpj": "11.222.333/0001-81",
                                 "telefone": "(62) 3222-1100", "cep": "74000-000", "uf": "XX"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("cnpj", "telefone", "cep", "uf")));

        verify(fornecedorService, never()).create(any());
    }

    @Test
    void deveRetornar409ComCnpjDuplicado() throws Exception {
        when(fornecedorService.create(any(CreateFornecedorDTO.class)))
                .thenThrow(new ResourceAlreadyExistsException("CNPJ já cadastrado"));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCadastro()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CNPJ já cadastrado"))
                .andExpect(jsonPath("$.message").value("Já existe um registro com esse dado"));
    }

    @Test
    void deveRetornar400ComJsonMalFormado() throws Exception {
        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"razaoSocial\": \"Distribuidora\", "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Corpo da requisição inválido"))
                .andExpect(jsonPath("$.message").value("Verifique o formato dos dados enviados"));
    }

    @Test
    void deveListarComPaginacaoPadraoOrdenadaPorRazaoSocial() throws Exception {
        when(fornecedorService.findAll(any(FornecedorFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resposta(1L, Status.ATIVO)), PageRequest.of(0, 10), 1));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].razaoSocial").value("Distribuidora Teste Ltda"))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(fornecedorService).findAll(any(FornecedorFilterDTO.class), pageable.capture());
        assertThat(pageable.getValue().getPageSize()).isEqualTo(10);
        assertThat(pageable.getValue().getSort()).isEqualTo(Sort.by("razaoSocial"));
    }

    @Test
    void deveLimitarTamanhoDaPaginaA100() throws Exception {
        when(fornecedorService.findAll(any(FornecedorFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get(URL).param("size", "500")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(fornecedorService).findAll(any(FornecedorFilterDTO.class), pageable.capture());
        assertThat(pageable.getValue().getPageSize()).isEqualTo(100);
    }

    @Test
    void deveRepassarFiltrosRecebidosPorQueryParams() throws Exception {
        when(fornecedorService.findAll(any(FornecedorFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get(URL).param("busca", "11.222.333").param("uf", "GO").param("status", "INATIVO"))
                .andExpect(status().isOk());

        verify(fornecedorService).findAll(eq(new FornecedorFilterDTO("11.222.333", "GO", Status.INATIVO)), any());
    }

    @Test
    void deveRetornar400QuandoStatusDoFiltroForInvalido() throws Exception {
        mockMvc.perform(get(URL).param("status", "XYZ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("status"))
                .andExpect(jsonPath("$.errors[0].message").value("Valor inválido"));

        verify(fornecedorService, never()).findAll(any(), any());
    }

    @Test
    void deveBuscarPorId() throws Exception {
        when(fornecedorService.findById(1L)).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cnpj").value(CNPJ))
                .andExpect(jsonPath("$.cidade").value("Goiânia"));
    }

    @Test
    void deveRetornar404QuandoFornecedorNaoExiste() throws Exception {
        when(fornecedorService.findById(99L)).thenThrow(new ResourceNotFoundException("Fornecedor não encontrado"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Fornecedor não encontrado"))
                .andExpect(jsonPath("$.message").value("Não encontrado"))
                .andExpect(jsonPath("$.path").value(URL + "/99"));
    }

    @Test
    void deveRetornar400QuandoIdNaoENumerico() throws Exception {
        mockMvc.perform(get(URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parâmetro inválido"));
    }

    @Test
    void deveEditarEInativarFornecedor() throws Exception {
        when(fornecedorService.update(eq(1L), any(UpdateFornecedorDTO.class))).thenReturn(resposta(1L, Status.INATIVO));

        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("INATIVO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));

        ArgumentCaptor<UpdateFornecedorDTO> dto = ArgumentCaptor.forClass(UpdateFornecedorDTO.class);
        verify(fornecedorService).update(eq(1L), dto.capture());
        assertThat(dto.getValue().status()).isEqualTo(Status.INATIVO);
    }

    @Test
    void deveReativarFornecedor() throws Exception {
        when(fornecedorService.update(eq(1L), any(UpdateFornecedorDTO.class))).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("ATIVO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"));

        ArgumentCaptor<UpdateFornecedorDTO> dto = ArgumentCaptor.forClass(UpdateFornecedorDTO.class);
        verify(fornecedorService).update(eq(1L), dto.capture());
        assertThat(dto.getValue().status()).isEqualTo(Status.ATIVO);
    }

    @Test
    void deveRetornar409NaEdicaoComCnpjDeOutroFornecedor() throws Exception {
        when(fornecedorService.update(eq(1L), any(UpdateFornecedorDTO.class)))
                .thenThrow(new ResourceAlreadyExistsException("CNPJ já cadastrado"));

        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("ATIVO")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CNPJ já cadastrado"));
    }

    @Test
    void deveRetornar400NaEdicaoSemStatus() throws Exception {
        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCadastro()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("status"))
                .andExpect(jsonPath("$.errors[0].message").value("O status é obrigatório"));

        verify(fornecedorService, never()).update(any(), any());
    }

    @Test
    void deveRetornar400NaEdicaoComStatusInvalido() throws Exception {
        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("XYZ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Corpo da requisição inválido"));

        verify(fornecedorService, never()).update(any(), any());
    }

    @Test
    void deveRetornar404AoEditarFornecedorInexistente() throws Exception {
        when(fornecedorService.update(eq(99L), any(UpdateFornecedorDTO.class)))
                .thenThrow(new ResourceNotFoundException("Fornecedor não encontrado"));

        mockMvc.perform(put(URL + "/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("ATIVO")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Fornecedor não encontrado"));
    }

    @Test
    void operadorNaoDeveExcluir() throws Exception {
        mockMvc.perform(delete(URL + "/1").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Acesso negado"))
                .andExpect(jsonPath("$.message").value("Seu perfil não tem permissão para esta operação"));

        verify(fornecedorService, never()).delete(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDeveExcluir() throws Exception {
        mockMvc.perform(delete(URL + "/1").with(csrf())).andExpect(status().isNoContent());

        verify(fornecedorService).delete(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar409AoExcluirFornecedorVinculado() throws Exception {
        doThrow(new ResourceInUseException(
                        "Fornecedor possui registros vinculados e não pode ser excluído. Inative o fornecedor"))
                .when(fornecedorService)
                .delete(1L);

        mockMvc.perform(delete(URL + "/1").with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Fornecedor possui registros vinculados e não pode ser excluído. Inative o fornecedor"))
                .andExpect(jsonPath("$.message").value("Registro vinculado a outras operações"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar404AoExcluirFornecedorInexistente() throws Exception {
        doThrow(new ResourceNotFoundException("Fornecedor não encontrado"))
                .when(fornecedorService)
                .delete(99L);

        mockMvc.perform(delete(URL + "/99").with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Fornecedor não encontrado"));
    }

    @Test
    @WithAnonymousUser
    void deveRetornar401SemAutenticacao() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());

        verify(fornecedorService, never()).findAll(any(), any());
    }

    private FornecedorResponseDTO resposta(Long id, Status status) {
        return new FornecedorResponseDTO(
                id,
                "Distribuidora Teste Ltda",
                CNPJ,
                "contato@fornecedor.test",
                "6232221100",
                "74000000",
                "Rua Teste",
                "100",
                null,
                "Setor Central",
                "Goiânia",
                "GO",
                status,
                LocalDateTime.of(2026, 12, 1, 10, 30));
    }

    private String corpoCadastro() {
        return """
                {"razaoSocial": "Distribuidora Teste Ltda", "cnpj": "%s", "email": "contato@fornecedor.test",
                 "telefone": "6232221100", "cep": "74000000", "logradouro": "Rua Teste", "numero": "100",
                 "bairro": "Setor Central", "cidade": "Goiânia", "uf": "GO"}
                """.formatted(CNPJ);
    }

    private String corpoEdicao(String status) {
        return """
                {"razaoSocial": "Distribuidora Teste Ltda", "cnpj": "%s", "telefone": "6232221100",
                 "cidade": "Goiânia", "uf": "GO", "status": "%s"}
                """.formatted(CNPJ, status);
    }
}
