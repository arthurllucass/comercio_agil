package br.com.comercioagil.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Servico;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.ServicoRepository;
import br.com.comercioagil.api.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = "api.security.token.secret=segredo-somente-para-testes")
class ServicoSegurancaIntegrationTest {

    private static final String URL = "/api/servicos";
    private static final String SENHA = "Senha@123";
    private static final String EMAIL_ADMIN = "admin.servico.teste@comercioagil.test";
    private static final String EMAIL_OPERADOR = "operador.servico.teste@comercioagil.test";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Categoria categoria;
    private Servico servico;

    @BeforeEach
    void prepararDados() {
        usuarioRepository.save(new Usuario(
                "Admin Teste",
                "11144477735",
                EMAIL_ADMIN,
                passwordEncoder.encode(SENHA),
                UserRole.ADMIN,
                Status.ATIVO));
        usuarioRepository.save(new Usuario(
                "Operador Teste",
                "52998224725",
                EMAIL_OPERADOR,
                passwordEncoder.encode(SENHA),
                UserRole.OPERADOR,
                Status.ATIVO));

        categoria = categoriaRepository.save(new Categoria("Zzteste Manutenção", null, CategoryType.SERVICO));

        Servico novo = new Servico();
        novo.setNome("Zzteste Formatação");
        novo.setPreco(new BigDecimal("150.00"));
        novo.setCategoria(categoria);
        servico = servicoRepository.saveAndFlush(novo);
    }

    @Test
    void deveRetornar401NoFormatoStandardErrorSemToken() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Não autenticado"))
                .andExpect(jsonPath("$.message").value("Faça login para acessar este recurso"))
                .andExpect(jsonPath("$.path").value(URL));
    }

    @Test
    void deveRetornar401ComTokenInvalido() throws Exception {
        mockMvc.perform(get(URL).header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void operadorDeveConsultarCadastrarEditarEInativar() throws Exception {
        String token = login(EMAIL_OPERADOR);

        mockMvc.perform(get(URL).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get(URL + "/" + servico.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoriaNome").value("Zzteste Manutenção"));

        mockMvc.perform(post(URL)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Zzteste Montagem", "preco": 200.00, "categoriaId": %d}
                                """.formatted(categoria.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(put(URL + "/" + servico.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Zzteste Formatação", "preco": 150.00, "categoriaId": %d,
                                 "status": "INATIVO"}
                                """.formatted(categoria.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    @Test
    void operadorNaoDeveExcluirERecebe403NoFormatoStandardError() throws Exception {
        String token = login(EMAIL_OPERADOR);

        mockMvc.perform(delete(URL + "/" + servico.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Acesso negado"))
                .andExpect(jsonPath("$.message").value("Seu perfil não tem permissão para esta operação"));
    }

    @Test
    void adminDeveExcluirServico() throws Exception {
        String token = login(EMAIL_ADMIN);

        mockMvc.perform(delete(URL + "/" + servico.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(URL + "/" + servico.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void usuarioInativoNaoDeveAcessarComTokenJaEmitido() throws Exception {
        String token = login(EMAIL_OPERADOR);

        Usuario operador = usuarioRepository.findAll().stream()
                .filter(usuario -> usuario.getEmail().equals(EMAIL_OPERADOR))
                .findFirst()
                .orElseThrow();
        operador.setStatus(Status.INATIVO);
        usuarioRepository.saveAndFlush(operador);

        mockMvc.perform(get(URL).header("Authorization", "Bearer " + token)).andExpect(status().isUnauthorized());
    }

    private String login(String email) throws Exception {
        String resposta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\", \"senha\": \"%s\"}".formatted(email, SENHA)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(resposta, "$.accessToken");
    }
}
