package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.ClienteRepository;
import br.com.comercioagil.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@Disabled("Pendente P-03: depende da tarefa Registro de vendas (entidade Venda e tabela vendas com FK cliente_id)")
@SpringBootTest
@Transactional
class ClienteExclusaoComVendaIntegrationTest {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void naoDeveExcluirClienteComVendaVinculada() {
        Usuario usuario = usuarioRepository.save(new Usuario(
                "Operador Venda Teste",
                "11144477735",
                "operador.venda.teste@comercioagil.test",
                "hash-ficticio",
                UserRole.OPERADOR,
                Status.ATIVO));

        Cliente cliente = clienteRepository.saveAndFlush(novoCliente("90000000021"));

        jdbcTemplate.update("""
                INSERT INTO vendas (cliente_id, usuario_id, data_venda, valor_total, status, status_pagamento)
                VALUES (?, ?, CURRENT_TIMESTAMP, 100.00, 'CONCLUIDA', 'PAGO')
                """, cliente.getId(), usuario.getId());

        assertThatThrownBy(() -> clienteService.delete(cliente.getId()))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessage("Cliente possui registros vinculados e não pode ser excluído. Inative o cliente");
    }

    @Test
    void deveExcluirClienteSemVendaVinculada() {
        Cliente cliente = clienteRepository.saveAndFlush(novoCliente("90000000022"));

        clienteService.delete(cliente.getId());

        assertThat(clienteRepository.existsById(cliente.getId())).isFalse();
    }

    private Cliente novoCliente(String documento) {
        Cliente cliente = new Cliente();
        cliente.setNome("Cliente Venda Teste");
        cliente.setTipo(ClientType.PESSOA_FISICA);
        cliente.setDocumento(documento);
        cliente.setTelefone("62999990000");
        cliente.setCep("74000000");
        return cliente;
    }
}
