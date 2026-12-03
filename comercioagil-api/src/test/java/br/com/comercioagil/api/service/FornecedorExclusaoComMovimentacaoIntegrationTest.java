package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Fornecedor;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.FornecedorRepository;
import br.com.comercioagil.api.repository.UsuarioRepository;
import java.util.UUID;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@Disabled(
        "Pendente P-01: depende da tarefa Movimentação de estoque (tabela movimentacoes_estoque com FK fornecedor_id)")
@SpringBootTest
@Transactional
@TestPropertySource(properties = "api.security.token.secret=segredo-somente-para-testes")
class FornecedorExclusaoComMovimentacaoIntegrationTest {

    @Autowired
    private FornecedorService fornecedorService;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void naoDeveExcluirFornecedorUsadoEmMovimentacaoDeEstoque() {
        Usuario usuario = usuarioRepository.save(new Usuario(
                "Operador Estoque Teste",
                "11144477735",
                "operador.estoque.fornecedor@comercioagil.test",
                "hash-ficticio",
                UserRole.OPERADOR,
                Status.ATIVO));

        Categoria categoria =
                categoriaRepository.save(new Categoria("Zzteste Periféricos Estoque", null, CategoryType.PRODUTO));

        Fornecedor fornecedor = fornecedorRepository.saveAndFlush(novoFornecedor());

        Long produtoId = jdbcTemplate.queryForObject("""
                INSERT INTO produtos (uuid, nome, descricao, preco, quantidade_estoque, estoque_minimo,
                                      categoria_id, status, data_criacao)
                VALUES (?, 'Zzteste Mouse Estoque', 'Mouse de teste', 50.00, 0, 1, ?, 'ATIVO', CURRENT_TIMESTAMP)
                RETURNING id
                """, Long.class, UUID.randomUUID(), categoria.getId());

        jdbcTemplate.update("""
                INSERT INTO movimentacoes_estoque (produto_id, fornecedor_id, usuario_id, tipo, quantidade,
                                                   data_movimentacao)
                VALUES (?, ?, ?, 'ENTRADA', 10, CURRENT_TIMESTAMP)
                """, produtoId, fornecedor.getId(), usuario.getId());

        assertThatThrownBy(() -> fornecedorService.delete(fornecedor.getId()))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessage("Fornecedor possui registros vinculados e não pode ser excluído. Inative o fornecedor");
    }

    @Test
    void deveExcluirFornecedorSemMovimentacaoVinculada() {
        Fornecedor fornecedor = fornecedorRepository.saveAndFlush(novoFornecedor());

        fornecedorService.delete(fornecedor.getId());

        assertThat(fornecedorRepository.existsById(fornecedor.getId())).isFalse();
    }

    private Fornecedor novoFornecedor() {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setRazaoSocial("Zzteste Distribuidora Estoque Ltda");
        fornecedor.setCnpj("11222333000181");
        fornecedor.setTelefone("6232221100");
        return fornecedor;
    }
}
