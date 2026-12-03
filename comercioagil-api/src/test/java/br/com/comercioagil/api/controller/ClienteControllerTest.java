package br.com.comercioagil.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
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

import br.com.comercioagil.api.dto.cliente.filter.ClienteFilterDTO;
import br.com.comercioagil.api.dto.cliente.request.CreateClienteDTO;
import br.com.comercioagil.api.dto.cliente.request.UpdateClienteDTO;
import br.com.comercioagil.api.dto.cliente.response.ClienteResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.service.ClienteService;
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
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ClienteController.class)
@Import(ClienteControllerTest.MethodSecurityTestConfig.class)
@WithMockUser(roles = "OPERADOR")
class ClienteControllerTest {

    private static final String URL = "/api/clientes";
    private static final String CPF = "52998224725";
    private static final String CNPJ = "11222333000181";

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityTestConfig {}

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @Test
    void deveCadastrarClienteERetornarLocation() throws Exception {
        when(clienteService.create(any(CreateClienteDTO.class))).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoPessoaFisica()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/clientes/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void deveRetornarConflitoQuandoDocumentoDuplicado() throws Exception {
        when(clienteService.create(any(CreateClienteDTO.class)))
                .thenThrow(new ResourceAlreadyExistsException("Documento já cadastrado"));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoPessoaFisica()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Documento já cadastrado"))
                .andExpect(jsonPath("$.message").value("Já existe um registro com esse dado"))
                .andExpect(jsonPath("$.path").value(URL));
    }

    @Test
    void deveRejeitarCpfInvalidoParaPessoaFisica() throws Exception {
        String corpo = corpo("PESSOA_FISICA", "52998224700", "\"62999990000\"", "\"74000000\"", "\"GO\"", null);

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Dados inválidos"))
                .andExpect(jsonPath("$.message").value("Verifique os campos informados"))
                .andExpect(jsonPath("$.errors[0].field").value("cpf"))
                .andExpect(jsonPath("$.errors[0].message").value("CPF inválido"));

        verify(clienteService, never()).create(any());
    }

    @Test
    void deveRejeitarCpfInformadoParaPessoaJuridica() throws Exception {
        String corpo = corpo("PESSOA_JURIDICA", CPF, "\"62999990000\"", "\"74000000\"", "\"GO\"", null);

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("cnpj"))
                .andExpect(jsonPath("$.errors[0].message").value("CNPJ inválido"));
    }

    @Test
    void deveExigirTodosOsCamposObrigatorios() throws Exception {
        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field")
                        .value(containsInAnyOrder("nome", "tipo", "documento", "telefone", "cep")))
                .andExpect(jsonPath("$.errors[*].message")
                        .value(containsInAnyOrder(
                                "O nome é obrigatório",
                                "O tipo de pessoa é obrigatório",
                                "O documento é obrigatório",
                                "O telefone é obrigatório",
                                "O CEP é obrigatório")));
    }

    @Test
    void deveRejeitarCamposAcimaDoTamanhoMaximo() throws Exception {
        String corpo = """
                {
                  "nome": "%s",
                  "tipo": "PESSOA_FISICA",
                  "documento": "%s",
                  "telefone": "62999990000",
                  "cep": "74000000",
                  "logradouro": "%s",
                  "numero": "%s",
                  "complemento": "%s",
                  "bairro": "%s",
                  "cidade": "%s"
                }
                """.formatted(
                        "a".repeat(151),
                        CPF,
                        "a".repeat(151),
                        "1".repeat(11),
                        "a".repeat(101),
                        "a".repeat(101),
                        "a".repeat(101));

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].message")
                        .value(containsInAnyOrder(
                                "O nome deve ter no máximo 150 caracteres",
                                "O logradouro deve ter no máximo 150 caracteres",
                                "O número deve ter no máximo 10 caracteres",
                                "O complemento deve ter no máximo 100 caracteres",
                                "O bairro deve ter no máximo 100 caracteres",
                                "A cidade deve ter no máximo 100 caracteres")));
    }

    @Test
    void deveRejeitarEmailInvalido() throws Exception {
        String corpo = corpo("PESSOA_FISICA", CPF, "\"62999990000\"", "\"74000000\"", "\"GO\"", "\"email-invalido\"");

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("email"))
                .andExpect(jsonPath("$.errors[0].message").value("E-mail inválido"));
    }

    @Test
    void deveRejeitarTipoInexistenteNoCorpo() throws Exception {
        String corpo = corpo("GERENTE", CPF, "\"62999990000\"", "\"74000000\"", "\"GO\"", null);

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Corpo da requisição inválido"))
                .andExpect(jsonPath("$.message").value("Verifique o formato dos dados enviados"));
    }

    @Test
    void deveBuscarClientePorId() throws Exception {
        when(clienteService.findById(1L)).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.documento").value(CPF));
    }

    @Test
    void deveRetornarNaoEncontradoQuandoIdNaoExiste() throws Exception {
        when(clienteService.findById(99L)).thenThrow(new ResourceNotFoundException("Cliente não encontrado"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Cliente não encontrado"))
                .andExpect(jsonPath("$.message").value("Não encontrado"));
    }

    @Test
    void deveRejeitarIdComTipoErrado() throws Exception {
        mockMvc.perform(get(URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parâmetro inválido"));
    }

    @Test
    void deveListarClientesNoFormatoPaginado() throws Exception {
        when(clienteService.findAll(any(ClienteFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resposta(1L, Status.ATIVO)), PageRequest.of(0, 10), 1));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));
    }

    @Test
    void deveRepassarFiltrosEPaginacaoPadraoAoService() throws Exception {
        when(clienteService.findAll(any(ClienteFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get(URL).param("busca", "ana")
                        .param("tipo", "PESSOA_FISICA")
                        .param("status", "INATIVO"))
                .andExpect(status().isOk());

        ArgumentCaptor<ClienteFilterDTO> filtro = ArgumentCaptor.forClass(ClienteFilterDTO.class);
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(clienteService).findAll(filtro.capture(), pageable.capture());

        assertThat(filtro.getValue()).isEqualTo(new ClienteFilterDTO("ana", ClientType.PESSOA_FISICA, Status.INATIVO));
        assertThat(pageable.getValue().getPageSize()).isEqualTo(10);
        assertThat(pageable.getValue().getSort().getOrderFor("nome")).isNotNull();
    }

    @Test
    void deveLimitarTamanhoDaPaginaEm100() throws Exception {
        when(clienteService.findAll(any(ClienteFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get(URL).param("size", "500")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(clienteService).findAll(any(ClienteFilterDTO.class), pageable.capture());

        assertThat(pageable.getValue().getPageSize()).isEqualTo(100);
    }

    @Test
    void deveRejeitarFiltroComEnumInexistente() throws Exception {
        mockMvc.perform(get(URL).param("tipo", "GERENTE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("tipo"))
                .andExpect(jsonPath("$.errors[0].message").value("Valor inválido"));
    }

    @Test
    void deveEditarCliente() throws Exception {
        when(clienteService.update(eq(1L), any(UpdateClienteDTO.class))).thenReturn(resposta(1L, Status.INATIVO));

        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao(CPF, "INATIVO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    @Test
    void deveReativarCliente() throws Exception {
        when(clienteService.update(eq(1L), any(UpdateClienteDTO.class))).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao(CPF, "ATIVO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"));

        ArgumentCaptor<UpdateClienteDTO> dto = ArgumentCaptor.forClass(UpdateClienteDTO.class);
        verify(clienteService).update(eq(1L), dto.capture());
        assertThat(dto.getValue().status()).isEqualTo(Status.ATIVO);
    }

    @Test
    void deveExigirStatusNaEdicao() throws Exception {
        String corpo = corpo("PESSOA_FISICA", CPF, "\"62999990000\"", "\"74000000\"", "\"GO\"", null);

        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("status"))
                .andExpect(jsonPath("$.errors[0].message").value("O status é obrigatório"));
    }

    @Test
    void deveRejeitarCpfInvalidoNaEdicao() throws Exception {
        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao("52998224700", "ATIVO")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("cpf"));

        verify(clienteService, never()).update(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDeveExcluirCliente() throws Exception {
        mockMvc.perform(delete(URL + "/1").with(csrf())).andExpect(status().isNoContent());

        verify(clienteService).delete(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornarConflitoAoExcluirClienteComVinculos() throws Exception {
        doThrow(new ResourceInUseException(
                        "Cliente possui registros vinculados e não pode ser excluído. Inative o cliente"))
                .when(clienteService)
                .delete(1L);

        mockMvc.perform(delete(URL + "/1").with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Cliente possui registros vinculados e não pode ser excluído. Inative o cliente"))
                .andExpect(jsonPath("$.message").value("Registro vinculado a outras operações"));
    }

    @Test
    void operadorNaoDeveExcluirCliente() throws Exception {
        mockMvc.perform(delete(URL + "/1").with(csrf())).andExpect(status().isForbidden());

        verify(clienteService, never()).delete(any());
    }

    @Test
    void operadorDeveConsultarCadastrarEEditar() throws Exception {
        when(clienteService.findById(1L)).thenReturn(resposta(1L, Status.ATIVO));
        when(clienteService.create(any(CreateClienteDTO.class))).thenReturn(resposta(1L, Status.ATIVO));
        when(clienteService.update(eq(1L), any(UpdateClienteDTO.class))).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(get(URL + "/1")).andExpect(status().isOk());
        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoPessoaFisica()))
                .andExpect(status().isCreated());
        mockMvc.perform(put(URL + "/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEdicao(CPF, "INATIVO")))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveAceitarCnpjValidoParaPessoaJuridica() throws Exception {
        when(clienteService.create(any(CreateClienteDTO.class))).thenReturn(resposta(2L, Status.ATIVO));
        String corpo = corpo("PESSOA_JURIDICA", CNPJ, "\"6232221100\"", "\"74000000\"", "\"SP\"", null);

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());
    }

    @Test
    void deveRejeitarDocumentoTelefoneECepComPontuacao() throws Exception {
        String corpo = corpo("PESSOA_FISICA", "529.982.247-25", "\"(62) 99999-0000\"", "\"74000-000\"", "\"GO\"", null);

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field").value(hasItem("documento")))
                .andExpect(jsonPath("$.errors[*].field").value(hasItem("telefone")))
                .andExpect(jsonPath("$.errors[*].field").value(hasItem("cep")));
    }

    @Test
    void deveRejeitarUfInexistente() throws Exception {
        String corpo = corpo("PESSOA_FISICA", CPF, "\"62999990000\"", "\"74000000\"", "\"XX\"", null);

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("uf"))
                .andExpect(jsonPath("$.errors[0].message").value("UF inválida"));
    }

    @Test
    @WithAnonymousUser
    void deveNegarAcessoSemUsuarioAutenticado() throws Exception {
        mockMvc.perform(get(URL + "/1").accept(MediaType.APPLICATION_JSON)).andExpect(status().isUnauthorized());

        verify(clienteService, never()).findById(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDeveConsultarCliente() throws Exception {
        when(clienteService.findById(1L)).thenReturn(resposta(1L, Status.ATIVO));

        mockMvc.perform(get(URL + "/1")).andExpect(status().isOk());
    }

    private String corpoPessoaFisica() {
        return corpo("PESSOA_FISICA", CPF, "\"62999990000\"", "\"74000000\"", "\"GO\"", "\"cliente@teste.com\"");
    }

    private String corpoEdicao(String documento, String status) {
        return """
                {
                  "nome": "Cliente Teste",
                  "tipo": "PESSOA_FISICA",
                  "documento": "%s",
                  "telefone": "62999990000",
                  "cep": "74000000",
                  "uf": "GO",
                  "status": "%s"
                }
                """.formatted(documento, status);
    }

    private String corpo(String tipo, String documento, String telefone, String cep, String uf, String email) {
        return """
                {
                  "nome": "Cliente Teste",
                  "tipo": "%s",
                  "documento": "%s",
                  "telefone": %s,
                  "cep": %s,
                  "uf": %s,
                  "email": %s
                }
                """.formatted(tipo, documento, telefone, cep, uf, email);
    }

    private ClienteResponseDTO resposta(Long id, Status status) {
        return new ClienteResponseDTO(
                id,
                "Cliente Teste",
                ClientType.PESSOA_FISICA,
                CPF,
                "cliente@teste.com",
                "62999990000",
                "74000000",
                null,
                null,
                null,
                null,
                null,
                "GO",
                status,
                null);
    }
}
