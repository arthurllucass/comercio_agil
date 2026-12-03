package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Servico;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.ServicoRepository;
import br.com.comercioagil.api.repository.UsuarioRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@Disabled("Pendente P-01: depende da tarefa Registro de vendas (tabelas vendas e itens_venda com FK servico_id)")
@SpringBootTest
@Transactional
@TestPropertySource(properties = "api.security.token.secret=segredo-somente-para-testes")
class ServicoExclusaoComVendaIntegrationTest {

    @Autowired
    private ServicoService servicoService;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void naoDeveExcluirServicoUsadoEmItemDeVenda() {
        Usuario usuario = usuarioRepository.save(new Usuario(
                "Operador Venda Teste",
                "11144477735",
                "operador.venda.servico@comercioagil.test",
                "hash-ficticio",
                UserRole.OPERADOR,
                Status.ATIVO));

        Servico servico = servicoRepository.saveAndFlush(novoServico());

        Long vendaId = jdbcTemplate.queryForObject("""
                INSERT INTO vendas (usuario_id, data_venda, valor_total, status, status_pagamento)
                VALUES (?, CURRENT_TIMESTAMP, 150.00, 'CONCLUIDA', 'PAGO')
                RETURNING id
                """, Long.class, usuario.getId());

        jdbcTemplate.update("""
                INSERT INTO itens_venda (venda_id, servico_id, quantidade, preco_unitario, subtotal)
                VALUES (?, ?, 1, 150.00, 150.00)
                """, vendaId, servico.getId());

        assertThatThrownBy(() -> servicoService.delete(servico.getId()))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessage("Serviço possui registros vinculados e não pode ser excluído. Inative o serviço");
    }

    @Test
    void deveExcluirServicoSemVendaVinculada() {
        Servico servico = servicoRepository.saveAndFlush(novoServico());

        servicoService.delete(servico.getId());

        assertThat(servicoRepository.existsById(servico.getId())).isFalse();
    }

    private Servico novoServico() {
        Categoria categoria =
                categoriaRepository.save(new Categoria("Zzteste Manutenção Venda", null, CategoryType.SERVICO));

        Servico servico = new Servico();
        servico.setNome("Zzteste Formatação Venda");
        servico.setPreco(new BigDecimal("150.00"));
        servico.setCategoria(categoria);
        return servico;
    }
}
