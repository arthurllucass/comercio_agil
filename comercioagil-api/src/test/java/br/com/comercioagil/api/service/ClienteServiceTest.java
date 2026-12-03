package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.comercioagil.api.dto.cliente.request.CreateClienteDTO;
import br.com.comercioagil.api.dto.cliente.request.UpdateClienteDTO;
import br.com.comercioagil.api.dto.cliente.response.ClienteResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.ClienteMapper;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.ClienteRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    private static final String CPF = "52998224725";

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ClienteMapper clienteMapper;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void deveCriarClienteQuandoDocumentoNaoCadastrado() {
        CreateClienteDTO dto = criarDTO();
        Cliente cliente = new Cliente();
        ClienteResponseDTO resposta = criarResposta(1L);

        when(clienteRepository.existsByDocumento(CPF)).thenReturn(false);
        when(clienteMapper.toEntity(dto)).thenReturn(cliente);
        when(clienteRepository.save(cliente)).thenReturn(cliente);
        when(clienteMapper.toResponseDTO(cliente)).thenReturn(resposta);

        assertThat(clienteService.create(dto)).isEqualTo(resposta);
    }

    @Test
    void deveImpedirCadastroComDocumentoDuplicado() {
        when(clienteRepository.existsByDocumento(CPF)).thenReturn(true);

        assertThatThrownBy(() -> clienteService.create(criarDTO()))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessage("Documento já cadastrado");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deveLancarNaoEncontradoQuandoIdNaoExiste() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Cliente não encontrado");
    }

    @Test
    void deveImpedirEdicaoComDocumentoDeOutroCliente() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(new Cliente()));
        when(clienteRepository.existsByDocumentoAndIdNot(CPF, 1L)).thenReturn(true);

        assertThatThrownBy(() -> clienteService.update(1L, criarUpdateDTO()))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessage("Documento já cadastrado");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    void devePermitirEdicaoMantendoOProprioDocumento() {
        Cliente cliente = new Cliente();
        UpdateClienteDTO dto = criarUpdateDTO();
        ClienteResponseDTO resposta = criarResposta(1L);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.existsByDocumentoAndIdNot(CPF, 1L)).thenReturn(false);
        when(clienteRepository.save(cliente)).thenReturn(cliente);
        when(clienteMapper.toResponseDTO(cliente)).thenReturn(resposta);

        assertThat(clienteService.update(1L, dto)).isEqualTo(resposta);

        verify(clienteMapper).updateEntity(dto, cliente);
    }

    @Test
    void deveLancarNaoEncontradoAoEditarIdInexistente() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.update(99L, criarUpdateDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Cliente não encontrado");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deveLancarNaoEncontradoAoExcluirIdInexistente() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Cliente não encontrado");

        verify(clienteRepository, never()).delete(any(Cliente.class));
    }

    @Test
    void deveExcluirClienteSemVinculos() {
        Cliente cliente = new Cliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        clienteService.delete(1L);

        verify(clienteRepository).delete(cliente);
        verify(clienteRepository).flush();
    }

    @Test
    void deveImpedirExclusaoDeClienteComVinculos() {
        Cliente cliente = new Cliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        doThrow(new DataIntegrityViolationException("fk"))
                .when(clienteRepository)
                .flush();

        assertThatThrownBy(() -> clienteService.delete(1L))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessage("Cliente possui registros vinculados e não pode ser excluído. Inative o cliente");
    }

    private CreateClienteDTO criarDTO() {
        return new CreateClienteDTO(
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
                "GO");
    }

    private UpdateClienteDTO criarUpdateDTO() {
        return new UpdateClienteDTO(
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
                Status.ATIVO);
    }

    private ClienteResponseDTO criarResposta(Long id) {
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
                Status.ATIVO,
                null);
    }
}
