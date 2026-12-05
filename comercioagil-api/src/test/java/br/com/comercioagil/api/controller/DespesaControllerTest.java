package br.com.comercioagil.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.comercioagil.api.config.security.SecurityConfig;
import br.com.comercioagil.api.config.security.TokenConfig;
import br.com.comercioagil.api.dto.despesa.filter.DespesaFilterDTO;
import br.com.comercioagil.api.dto.despesa.request.CreateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.request.UpdateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.response.DespesaResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.UsuarioRepository;
import br.com.comercioagil.api.service.DespesaService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(DespesaController.class)
@Import(SecurityConfig.class)
class DespesaControllerTest {

    private static final String CORPO_VALIDO = """
            {
              "descricao": "Conta de energia",
              "valor": 250.90,
              "dataDespesa": "2026-11-10",
              "dataPagamento": "2026-11-12",
              "statusPagamento": "PAGO",
              "categoriaId": 10
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DespesaService despesaService;

    @MockitoBean
    private TokenConfig tokenConfig;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private static RequestPostProcessor como(UserRole role) {
        Usuario usuario = new Usuario("Usuário Teste", "00000000000", "teste@teste.local", "hash", role, Status.ATIVO);
        usuario.setId(role == UserRole.ADMIN ? 1L : 2L);
        return authentication(new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities()));
    }

    private static DespesaResponseDTO resposta(Long id) {
        return new DespesaResponseDTO(
                id,
                "Conta de energia",
                new BigDecimal("250.90"),
                LocalDate.of(2026, 11, 10),
                LocalDate.of(2026, 11, 12),
                PaymentStatus.PAGO,
                10L,
                "Energia",
                1L,
                "Usuário Teste",
                LocalDateTime.of(2026, 11, 10, 9, 0));
    }

    @Test
    void createDeveResponder201ComLocationEUsuarioDoToken() throws Exception {
        when(despesaService.create(any(CreateDespesaDTO.class), any(Usuario.class)))
                .thenReturn(resposta(7L));

        mockMvc.perform(post("/api/despesas")
                        .with(como(UserRole.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/despesas/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.statusPagamento").value("PAGO"));

        verify(despesaService).create(any(CreateDespesaDTO.class), argThat(usuario -> usuario.getId() == 1L));
    }

    @Test
    void createDeveResponder400QuandoValorNaoForPositivo() throws Exception {
        String corpo = CORPO_VALIDO.replace("250.90", "0");

        mockMvc.perform(post("/api/despesas")
                        .with(como(UserRole.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors[0].field").value("valor"))
                .andExpect(jsonPath("$.errors[0].message").value("O valor deve ser maior que zero"));

        verifyNoInteractions(despesaService);
    }

    @Test
    void createDeveResponder400QuandoValorForNegativo() throws Exception {
        String corpo = CORPO_VALIDO.replace("250.90", "-10.00");

        mockMvc.perform(post("/api/despesas")
                        .with(como(UserRole.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("valor"));

        verifyNoInteractions(despesaService);
    }

    @Test
    void findByIdDeveResponder404QuandoNaoExiste() throws Exception {
        when(despesaService.findById(404L)).thenThrow(new ResourceNotFoundException("Despesa não encontrada"));

        mockMvc.perform(get("/api/despesas/404").with(como(UserRole.ADMIN)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Despesa não encontrada"))
                .andExpect(jsonPath("$.message").value("Não encontrado"));
    }

    @Test
    void findAllDeveRepassarFiltrosEPaginacao() throws Exception {
        when(despesaService.findAll(any(DespesaFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resposta(7L)), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/despesas")
                        .with(como(UserRole.ADMIN))
                        .param("descricao", "energia")
                        .param("categoriaId", "10")
                        .param("dataInicio", "2026-11-01")
                        .param("dataFim", "2026-11-30")
                        .param("statusPagamento", "PAGO")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(7))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        verify(despesaService)
                .findAll(
                        eq(new DespesaFilterDTO(
                                "energia",
                                10L,
                                LocalDate.of(2026, 11, 1),
                                LocalDate.of(2026, 11, 30),
                                PaymentStatus.PAGO)),
                        argThat(pageable -> pageable.getPageSize() == 10 && pageable.getPageNumber() == 0));
    }

    @Test
    void updateDeveResponder200() throws Exception {
        when(despesaService.update(eq(7L), any(UpdateDespesaDTO.class))).thenReturn(resposta(7L));

        mockMvc.perform(put("/api/despesas/7")
                        .with(como(UserRole.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void deleteDeveResponder204() throws Exception {
        mockMvc.perform(delete("/api/despesas/7").with(como(UserRole.ADMIN))).andExpect(status().isNoContent());

        verify(despesaService).delete(7L);
    }

    @Test
    void operadorNaoDeveAcessarDespesas() throws Exception {
        mockMvc.perform(get("/api/despesas").with(como(UserRole.OPERADOR)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Acesso negado"));
        mockMvc.perform(post("/api/despesas")
                        .with(como(UserRole.OPERADOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/despesas/7").with(como(UserRole.OPERADOR))).andExpect(status().isForbidden());

        verifyNoInteractions(despesaService);
    }

    @Test
    void requisicaoSemAutenticacaoDeveResponder401() throws Exception {
        mockMvc.perform(get("/api/despesas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Não autenticado"));

        verifyNoInteractions(despesaService);
    }
}
