package br.com.comercioagil.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.comercioagil.api.config.security.SecurityConfig;
import br.com.comercioagil.api.config.security.TokenConfig;
import br.com.comercioagil.api.dto.alerta.filter.AlertaFilterDTO;
import br.com.comercioagil.api.dto.alerta.response.AlertaResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.UsuarioRepository;
import br.com.comercioagil.api.service.AlertaService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(AlertaController.class)
@Import(SecurityConfig.class)
class AlertaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlertaService alertaService;

    @MockitoBean
    private TokenConfig tokenConfig;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private static RequestPostProcessor como(UserRole role) {
        Usuario usuario = new Usuario("Usuário Teste", "00000000000", "teste@teste.local", "hash", role, Status.ATIVO);
        return authentication(new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities()));
    }

    private static AlertaResponseDTO resposta(boolean visualizado) {
        return new AlertaResponseDTO(
                1L,
                "REPOSICAO",
                "Estoque baixo",
                "Saldo menor ou igual ao estoque mínimo",
                LocalDateTime.of(2026, 12, 1, 8, 0),
                visualizado,
                Status.ATIVO,
                3L,
                "Mouse",
                2,
                5);
    }

    @Test
    void findAllDeveListarComFiltrosEPaginacao() throws Exception {
        when(alertaService.findAll(any(AlertaFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resposta(false)), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/alertas")
                        .with(como(UserRole.ADMIN))
                        .param("status", "ATIVO")
                        .param("visualizado", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].produtoQuantidadeEstoque").value(2))
                .andExpect(jsonPath("$.content[0].produtoEstoqueMinimo").value(5))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        verify(alertaService)
                .findAll(
                        eq(new AlertaFilterDTO(Status.ATIVO, false)),
                        argThat(pageable -> pageable.getPageSize() == 10
                                && pageable.getSort().equals(Sort.by(Sort.Direction.DESC, "dataGeracao"))));
    }

    @Test
    void marcarComoVisualizadoDeveResponder200() throws Exception {
        when(alertaService.marcarComoVisualizado(1L)).thenReturn(resposta(true));

        mockMvc.perform(patch("/api/alertas/1/visualizado").with(como(UserRole.ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visualizado").value(true));
    }

    @Test
    void marcarComoVisualizadoDeveResponder404QuandoNaoExiste() throws Exception {
        when(alertaService.marcarComoVisualizado(404L))
                .thenThrow(new ResourceNotFoundException("Alerta não encontrado"));

        mockMvc.perform(patch("/api/alertas/404/visualizado").with(como(UserRole.ADMIN)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Alerta não encontrado"))
                .andExpect(jsonPath("$.message").value("Não encontrado"));
    }

    @Test
    void operadorNaoDeveAcessarAlertas() throws Exception {
        mockMvc.perform(get("/api/alertas").with(como(UserRole.OPERADOR))).andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/alertas/1/visualizado").with(como(UserRole.OPERADOR)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(alertaService);
    }

    @Test
    void requisicaoSemAutenticacaoDeveResponder401() throws Exception {
        mockMvc.perform(get("/api/alertas")).andExpect(status().isUnauthorized());

        verifyNoInteractions(alertaService);
    }
}
