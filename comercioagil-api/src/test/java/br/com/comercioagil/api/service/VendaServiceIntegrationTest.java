package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.comercioagil.api.dto.venda.request.CreateItemVendaDTO;
import br.com.comercioagil.api.dto.venda.request.CreateVendaDTO;
import br.com.comercioagil.api.dto.venda.response.VendaResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.SaleStatus;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.ClienteRepository;
import br.com.comercioagil.api.repository.ProdutoRepository;
import br.com.comercioagil.api.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@DisplayName("Integração: registro de venda com baixa de estoque")
class VendaServiceIntegrationTest {

    private static final String EMAIL_USUARIO = "teste.integracao.venda@comercioagil.test";
    private static final String CPF_USUARIO = "90000000001";
    private static final String DOCUMENTO_CLIENTE = "90000000002";
    private static final String NOME_CATEGORIA = "Categoria Teste Integração Venda";

    @Autowired
    private VendaService vendaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Usuario usuario;
    private Cliente cliente;
    private Produto produtoA;
    private Produto produtoB;

    @BeforeEach
    void prepararDados() {
        limparDados();

        usuario = usuarioRepository.save(new Usuario(
                "Usuário Teste Integração",
                CPF_USUARIO,
                EMAIL_USUARIO,
                "senha-ficticia-sem-uso",
                UserRole.OPERADOR,
                Status.ATIVO));

        Categoria categoria = categoriaRepository.save(
                new Categoria(NOME_CATEGORIA, "Usada só no teste de integração", CategoryType.PRODUTO));

        produtoA = salvarProduto("Produto Teste A", new BigDecimal("100.00"), 10, categoria);
        produtoB = salvarProduto("Produto Teste B", new BigDecimal("50.00"), 5, categoria);

        cliente = clienteRepository.save(novoCliente());
    }

    @AfterEach
    void removerDados() {
        limparDados();
    }

    @Test
    @DisplayName("Venda válida grava a venda e baixa o estoque de cada produto")
    void deveRegistrarVendaEBaixarEstoque() {
        CreateVendaDTO dto = new CreateVendaDTO(
                cliente.getId(),
                PaymentStatus.PAGO,
                List.of(
                        new CreateItemVendaDTO(produtoA.getId(), null, 2),
                        new CreateItemVendaDTO(produtoB.getId(), null, 1)));

        VendaResponseDTO venda = vendaService.create(dto, usuario);

        assertThat(venda.id()).isNotNull();
        assertThat(venda.status()).isEqualTo(SaleStatus.CONCLUIDA);
        assertThat(venda.statusPagamento()).isEqualTo(PaymentStatus.PAGO);
        assertThat(venda.valorTotal()).isEqualByComparingTo("250.00");
        assertThat(venda.itens()).hasSize(2);

        assertThat(contarVendasDoUsuario()).isEqualTo(1);
        assertThat(contarItensDasVendasDoUsuario()).isEqualTo(2);
        assertThat(contarSaidasDoUsuario()).isEqualTo(2);
        assertThat(estoqueAtual(produtoA)).isEqualTo(8);
        assertThat(estoqueAtual(produtoB)).isEqualTo(4);
    }

    @Test
    @DisplayName("Venda com estoque insuficiente é recusada informando o produto")
    void deveRecusarVendaComEstoqueInsuficiente() {
        CreateVendaDTO dto = new CreateVendaDTO(
                cliente.getId(), PaymentStatus.PENDENTE, List.of(new CreateItemVendaDTO(produtoB.getId(), null, 6)));

        assertThatThrownBy(() -> vendaService.create(dto, usuario))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Produto Teste B: Saldo insuficiente. Estoque atual: 5");

        assertThat(contarVendasDoUsuario()).isZero();
        assertThat(estoqueAtual(produtoB)).isEqualTo(5);
    }

    @Test
    @DisplayName("Venda recusada no segundo item desfaz a baixa já feita no primeiro (rollback integral)")
    void deveDesfazerTudoQuandoUmItemNaoTemEstoque() {
        CreateVendaDTO dto = new CreateVendaDTO(
                cliente.getId(),
                PaymentStatus.PAGO,
                List.of(
                        new CreateItemVendaDTO(produtoA.getId(), null, 3),
                        new CreateItemVendaDTO(produtoB.getId(), null, 6)));

        assertThatThrownBy(() -> vendaService.create(dto, usuario)).isInstanceOf(BusinessException.class);

        assertThat(contarVendasDoUsuario()).isZero();
        assertThat(contarItensDasVendasDoUsuario()).isZero();
        assertThat(contarSaidasDoUsuario()).isZero();
        assertThat(estoqueAtual(produtoA)).isEqualTo(10);
        assertThat(estoqueAtual(produtoB)).isEqualTo(5);
    }

    private Produto salvarProduto(String nome, BigDecimal preco, int estoque, Categoria categoria) {
        Produto produto = new Produto(nome, "Produto fictício do teste de integração", preco, estoque, 1);
        produto.setCategoria(categoria);
        return produtoRepository.save(produto);
    }

    private Cliente novoCliente() {
        Cliente novo = new Cliente();
        novo.setNome("Cliente Teste Integração");
        novo.setDocumento(DOCUMENTO_CLIENTE);
        novo.setTipo(ClientType.PESSOA_FISICA);
        novo.setTelefone("62999990000");
        novo.setCep("74000000");
        novo.setLogradouro("Rua de Teste");
        novo.setNumero("100");
        novo.setBairro("Centro");
        novo.setCidade("Goiânia");
        novo.setUf("GO");
        return novo;
    }

    private int estoqueAtual(Produto produto) {
        return produtoRepository.findById(produto.getId()).orElseThrow().getQuantidadeEstoque();
    }

    private int contarVendasDoUsuario() {
        return contar("SELECT COUNT(*) FROM vendas WHERE usuario_id = ?", usuario.getId());
    }

    private int contarItensDasVendasDoUsuario() {
        return contar(
                "SELECT COUNT(*) FROM itens_venda WHERE venda_id IN (SELECT id FROM vendas WHERE usuario_id = ?)",
                usuario.getId());
    }

    private int contarSaidasDoUsuario() {
        return contar(
                "SELECT COUNT(*) FROM movimentacoes_estoque WHERE usuario_id = ? AND tipo = 'SAIDA'", usuario.getId());
    }

    private int contar(String sql, Long usuarioId) {
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, usuarioId);
        return total == null ? 0 : total;
    }

    private void limparDados() {
        String usuarioDoTeste = "SELECT id FROM usuarios WHERE email = ?";
        String produtosDoTeste = "SELECT p.id FROM produtos p JOIN categorias c ON c.id = p.categoria_id "
                + "WHERE c.nome = ? AND c.tipo = 'PRODUTO'";

        jdbcTemplate.update(
                "DELETE FROM itens_venda WHERE venda_id IN (SELECT id FROM vendas WHERE usuario_id IN ("
                        + usuarioDoTeste + "))",
                EMAIL_USUARIO);
        jdbcTemplate.update("DELETE FROM vendas WHERE usuario_id IN (" + usuarioDoTeste + ")", EMAIL_USUARIO);
        jdbcTemplate.update(
                "DELETE FROM movimentacoes_estoque WHERE usuario_id IN (" + usuarioDoTeste + ")", EMAIL_USUARIO);
        jdbcTemplate.update("DELETE FROM alertas WHERE produto_id IN (" + produtosDoTeste + ")", NOME_CATEGORIA);
        jdbcTemplate.update("DELETE FROM produtos WHERE id IN (" + produtosDoTeste + ")", NOME_CATEGORIA);
        jdbcTemplate.update("DELETE FROM categorias WHERE nome = ? AND tipo = 'PRODUTO'", NOME_CATEGORIA);
        jdbcTemplate.update("DELETE FROM clientes WHERE documento = ?", DOCUMENTO_CLIENTE);
        jdbcTemplate.update("DELETE FROM refresh_tokens WHERE usuario_id IN (" + usuarioDoTeste + ")", EMAIL_USUARIO);
        jdbcTemplate.update("DELETE FROM usuarios WHERE email = ?", EMAIL_USUARIO);
    }
}
