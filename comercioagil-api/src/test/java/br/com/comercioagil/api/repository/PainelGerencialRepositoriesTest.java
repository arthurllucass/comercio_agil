package br.com.comercioagil.api.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoEstoqueBaixoResponseDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoMaisVendidoResponseDTO;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.model.entity.Despesa;
import br.com.comercioagil.api.model.entity.ItemVenda;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.entity.Venda;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.SaleStatus;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PainelGerencialRepositoriesTest {

    private static final List<String> VIEWS_DO_PAINEL = List.of(
            "vw_faturamento_diario", "vw_produtos_vendidos_diario", "vw_despesas_periodo", "vw_estoque_abaixo_minimo");

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private DespesaRepository despesaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    private String prefixo;
    private Categoria categoriaProduto;
    private Cliente cliente;
    private Usuario usuario;

    @BeforeEach
    void prepararDados() {
        Number viewsInstaladas = (Number) entityManager
                .createNativeQuery("select count(*) from information_schema.views where table_name in (:views)")
                .setParameter("views", VIEWS_DO_PAINEL)
                .getSingleResult();
        assumeTrue(
                viewsInstaladas.intValue() == VIEWS_DO_PAINEL.size(),
                "Execute database/05-views.sql antes destes testes para instalar as views do painel");

        prefixo = "PG " + UUID.randomUUID().toString().substring(0, 8) + " ";
        categoriaProduto = persistir(new Categoria(prefixo + "Produtos", "Categoria fictícia", CategoryType.PRODUTO));
        usuario = persistir(new Usuario(
                prefixo + "Usuário",
                documentoFicticio(),
                "painel-" + UUID.randomUUID() + "@comercioagil.test",
                "senha-ficticia-sem-uso",
                UserRole.OPERADOR,
                Status.ATIVO));
        cliente = persistir(novoCliente());
    }

    @Test
    void somaOFaturamentoDasVendasConcluidasNoPeriodo() {
        Produto cabo = novoProduto("Cabo HDMI", 100, 5, Status.ATIVO);
        registrarVenda(LocalDateTime.of(2099, 3, 5, 10, 0), SaleStatus.CONCLUIDA, item(cabo, 2, "500.00"));
        registrarVenda(LocalDateTime.of(2099, 3, 31, 23, 0), SaleStatus.CONCLUIDA, item(cabo, 1, "250.50"));
        registrarVenda(LocalDateTime.of(2099, 3, 10, 9, 0), SaleStatus.CANCELADA, item(cabo, 10, "500.00"));
        registrarVenda(LocalDateTime.of(2099, 4, 1, 0, 0), SaleStatus.CONCLUIDA, item(cabo, 1, "777.00"));

        assertThat(vendaRepository.somarFaturamento(LocalDate.of(2099, 3, 1), LocalDate.of(2099, 3, 31)))
                .isEqualByComparingTo("1250.50");
        assertThat(vendaRepository.somarFaturamento(LocalDate.of(2099, 3, 1), LocalDate.of(2099, 4, 1)))
                .isEqualByComparingTo("2027.50");
        assertThat(vendaRepository.somarFaturamento(LocalDate.of(2099, 7, 1), LocalDate.of(2099, 7, 31)))
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void buscaOsCincoProdutosMaisVendidosDoPeriodo() {
        Produto mouse = novoProduto("Mouse sem fio", 100, 5, Status.ATIVO);
        Produto teclado = novoProduto("Teclado mecânico", 100, 5, Status.ATIVO);
        Produto headset = novoProduto("Headset gamer", 100, 5, Status.ATIVO);
        Produto ssd = novoProduto("SSD 480 GB", 100, 5, Status.ATIVO);
        Produto cabo = novoProduto("Cabo HDMI", 100, 5, Status.ATIVO);
        Produto fonte = novoProduto("Fonte 500W", 100, 5, Status.ATIVO);

        registrarVenda(
                LocalDateTime.of(2099, 5, 2, 10, 0),
                SaleStatus.CONCLUIDA,
                item(mouse, 25, "10.00"),
                item(teclado, 30, "10.00"),
                item(ssd, 20, "10.00"));
        registrarVenda(
                LocalDateTime.of(2099, 5, 20, 16, 0),
                SaleStatus.CONCLUIDA,
                item(mouse, 15, "10.00"),
                item(headset, 30, "10.00"),
                item(cabo, 10, "10.00"),
                item(fonte, 5, "10.00"));
        registrarVenda(LocalDateTime.of(2099, 5, 10, 9, 0), SaleStatus.CANCELADA, item(fonte, 1000, "10.00"));
        registrarVenda(LocalDateTime.of(2099, 6, 1, 8, 0), SaleStatus.CONCLUIDA, item(cabo, 500, "10.00"));

        List<ProdutoMaisVendidoResponseDTO> maisVendidos =
                vendaRepository.buscarMaisVendidosPainel(LocalDate.of(2099, 5, 1), LocalDate.of(2099, 5, 31));

        assertThat(maisVendidos)
                .containsExactly(
                        new ProdutoMaisVendidoResponseDTO(mouse.getId(), mouse.getNome(), 40L),
                        new ProdutoMaisVendidoResponseDTO(headset.getId(), headset.getNome(), 30L),
                        new ProdutoMaisVendidoResponseDTO(teclado.getId(), teclado.getNome(), 30L),
                        new ProdutoMaisVendidoResponseDTO(ssd.getId(), ssd.getNome(), 20L),
                        new ProdutoMaisVendidoResponseDTO(cabo.getId(), cabo.getNome(), 10L));
        assertThat(vendaRepository.buscarMaisVendidosPainel(LocalDate.of(2099, 7, 1), LocalDate.of(2099, 7, 31)))
                .isEmpty();
    }

    @Test
    void somaAsDespesasPagasEPendentesDoPeriodo() {
        Categoria categoriaDespesa =
                persistir(new Categoria(prefixo + "Despesas", "Categoria fictícia", CategoryType.DESPESA));
        registrarDespesa(categoriaDespesa, LocalDate.of(2099, 3, 3), "300.00", PaymentStatus.PENDENTE);
        registrarDespesa(categoriaDespesa, LocalDate.of(2099, 3, 31), "150.25", PaymentStatus.PAGO);
        registrarDespesa(categoriaDespesa, LocalDate.of(2099, 4, 1), "999.00", PaymentStatus.PAGO);

        assertThat(despesaRepository.somarDespesas(LocalDate.of(2099, 3, 1), LocalDate.of(2099, 3, 31)))
                .isEqualByComparingTo("450.25");
        assertThat(despesaRepository.somarDespesas(LocalDate.of(2099, 7, 1), LocalDate.of(2099, 7, 31)))
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void buscaOsProdutosAtivosComEstoqueBaixoOrdenadosPeloNome() {
        Produto zeta = novoProduto("Zeta adaptador USB", 2, 5, Status.ATIVO);
        Produto alfa = novoProduto("Alfa pasta térmica", 5, 5, Status.ATIVO);
        novoProduto("Inativo sem estoque", 0, 5, Status.INATIVO);
        novoProduto("Normal com estoque", 10, 5, Status.ATIVO);
        entityManager.flush();

        List<ProdutoEstoqueBaixoResponseDTO> estoqueBaixo = produtoRepository.buscarEstoqueBaixo().stream()
                .filter(produto -> produto.nome().startsWith(prefixo))
                .toList();

        assertThat(estoqueBaixo)
                .containsExactly(
                        new ProdutoEstoqueBaixoResponseDTO(alfa.getId(), alfa.getNome(), 5, 5),
                        new ProdutoEstoqueBaixoResponseDTO(zeta.getId(), zeta.getNome(), 2, 5));
    }

    private Produto novoProduto(String nome, int quantidadeEstoque, int estoqueMinimo, Status status) {
        Produto produto = new Produto(
                prefixo + nome, "Produto fictício", new BigDecimal("10.00"), quantidadeEstoque, estoqueMinimo);
        produto.setCategoria(categoriaProduto);
        produto.setStatus(status);
        return persistir(produto);
    }

    private ItemVenda item(Produto produto, int quantidade, String precoUnitario) {
        BigDecimal preco = new BigDecimal(precoUnitario);
        return new ItemVenda(produto, null, quantidade, preco, preco.multiply(BigDecimal.valueOf(quantidade)));
    }

    private void registrarVenda(LocalDateTime dataVenda, SaleStatus status, ItemVenda... itens) {
        Venda venda = new Venda(cliente, usuario, PaymentStatus.PAGO);
        venda.setStatus(status);
        venda.setValorTotal(BigDecimal.ZERO);

        for (ItemVenda item : itens) {
            venda.setValorTotal(venda.getValorTotal().add(item.getSubtotal()));
        }

        persistir(venda);

        for (ItemVenda item : itens) {
            item.setVenda(venda);
            persistir(item);
        }

        entityManager.flush();
        entityManager
                .createNativeQuery("update vendas set data_venda = :dataVenda where id = :id")
                .setParameter("dataVenda", dataVenda)
                .setParameter("id", venda.getId())
                .executeUpdate();
    }

    private void registrarDespesa(Categoria categoria, LocalDate data, String valor, PaymentStatus statusPagamento) {
        Despesa despesa = new Despesa();
        despesa.setCategoria(categoria);
        despesa.setUsuario(usuario);
        despesa.setDescricao(prefixo + "Despesa fictícia");
        despesa.setValor(new BigDecimal(valor));
        despesa.setDataDespesa(data);
        despesa.setStatusPagamento(statusPagamento);
        despesa.setDataPagamento(statusPagamento == PaymentStatus.PAGO ? data : null);
        persistir(despesa);
        entityManager.flush();
    }

    private Cliente novoCliente() {
        Cliente novo = new Cliente();
        novo.setNome(prefixo + "Cliente");
        novo.setDocumento(documentoFicticio());
        novo.setTipo(ClientType.PESSOA_FISICA);
        novo.setTelefone("62999990000");
        novo.setCep("74000000");
        novo.setLogradouro("Rua Fictícia");
        novo.setNumero("1");
        novo.setBairro("Centro");
        novo.setCidade("Goiânia");
        novo.setUf("GO");
        novo.setStatus(Status.ATIVO);
        return novo;
    }

    private <T> T persistir(T entidade) {
        entityManager.persist(entidade);
        return entidade;
    }

    private String documentoFicticio() {
        return String.valueOf(Math.abs(UUID.randomUUID().getMostSignificantBits()))
                .concat("00000000000")
                .substring(0, 11);
    }
}
