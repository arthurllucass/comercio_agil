package br.com.comercioagil.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.comercioagil.api.config.security.SecurityConfig;
import br.com.comercioagil.api.config.security.TokenConfig;
import br.com.comercioagil.api.dto.painelgerencial.filter.PainelGerencialFilterDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.PainelGerencialResponseDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoEstoqueBaixoResponseDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoMaisVendidoResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.repository.UsuarioRepository;
import br.com.comercioagil.api.service.PainelGerencialService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PainelGerencialController.class)
@Import(SecurityConfig.class)
class PainelGerencialControllerTest {

    private static final String URL = "/api/painel-gerencial";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PainelGerencialService painelGerencialService;

    @MockitoBean
    private TokenConfig tokenConfig;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void configurarService() {
        when(painelGerencialService.consultar(any()))
                .thenReturn(new PainelGerencialResponseDTO(
                        new BigDecimal("15890.50"),
                        new BigDecimal("4200.00"),
                        List.of(new ProdutoMaisVendidoResponseDTO(7L, "Mouse sem fio", 40L)),
                        List.of(new ProdutoEstoqueBaixoResponseDTO(9L, "Cabo HDMI", 1, 5))));
    }

    @Test
    void adminConsultaOPainelSemInformarDatas() throws Exception {
        mockMvc.perform(get(URL).with(user("admin@comercioagil.test").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faturamentoTotal").value(15890.50))
                .andExpect(jsonPath("$.despesasTotais").value(4200.00))
                .andExpect(jsonPath("$.produtosMaisVendidos[0].produtoId").value(7))
                .andExpect(jsonPath("$.produtosMaisVendidos[0].produtoNome").value("Mouse sem fio"))
                .andExpect(
                        jsonPath("$.produtosMaisVendidos[0].quantidadeVendida").value(40))
                .andExpect(jsonPath("$.produtosEstoqueBaixo[0].id").value(9))
                .andExpect(jsonPath("$.produtosEstoqueBaixo[0].nome").value("Cabo HDMI"))
                .andExpect(
                        jsonPath("$.produtosEstoqueBaixo[0].quantidadeEstoque").value(1))
                .andExpect(jsonPath("$.produtosEstoqueBaixo[0].estoqueMinimo").value(5));

        verify(painelGerencialService).consultar(new PainelGerencialFilterDTO(null, null));
    }

    @Test
    void adminConsultaOPainelComPeriodo() throws Exception {
        mockMvc.perform(get(URL).param("dataInicio", "2026-04-01")
                        .param("dataFim", "2026-04-30")
                        .with(user("admin@comercioagil.test").roles("ADMIN")))
                .andExpect(status().isOk());

        verify(painelGerencialService)
                .consultar(new PainelGerencialFilterDTO(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30)));
    }

    @Test
    void periodoInvalidoRespondeBadRequest() throws Exception {
        when(painelGerencialService.consultar(any()))
                .thenThrow(new BusinessException("A data inicial não pode ser posterior à data final"));

        mockMvc.perform(get(URL).param("dataInicio", "2026-04-30")
                        .param("dataFim", "2026-04-01")
                        .with(user("admin@comercioagil.test").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("A data inicial não pode ser posterior à data final"))
                .andExpect(jsonPath("$.message").value("Operação não permitida"));
    }

    @Test
    void operadorNaoTemPermissao() throws Exception {
        mockMvc.perform(get(URL).with(user("operador@comercioagil.test").roles("OPERADOR")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Acesso negado"));

        verifyNoInteractions(painelGerencialService);
    }

    @Test
    void semAutenticacaoRespondeUnauthorized() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Não autenticado"));

        verifyNoInteractions(painelGerencialService);
    }
}
