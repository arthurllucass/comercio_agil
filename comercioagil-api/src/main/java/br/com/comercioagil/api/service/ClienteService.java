package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.cliente.filter.ClienteFilterDTO;
import br.com.comercioagil.api.dto.cliente.request.CreateClienteDTO;
import br.com.comercioagil.api.dto.cliente.request.UpdateClienteDTO;
import br.com.comercioagil.api.dto.cliente.response.ClienteResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.ClienteMapper;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.repository.ClienteRepository;
import br.com.comercioagil.api.specification.ClienteSpecification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> findAll(ClienteFilterDTO filtro, Pageable pageable) {
        return clienteRepository
                .findAll(ClienteSpecification.comFiltros(filtro), pageable)
                .map(clienteMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO findById(Long id) {
        return clienteMapper.toResponseDTO(findEntityById(id));
    }

    @Transactional
    public ClienteResponseDTO create(CreateClienteDTO dto) {
        if (clienteRepository.existsByDocumento(dto.documento())) {
            throw new ResourceAlreadyExistsException("Documento já cadastrado");
        }

        Cliente cliente = clienteMapper.toEntity(dto);

        return clienteMapper.toResponseDTO(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponseDTO update(Long id, UpdateClienteDTO dto) {
        Cliente cliente = findEntityById(id);

        if (clienteRepository.existsByDocumentoAndIdNot(dto.documento(), id)) {
            throw new ResourceAlreadyExistsException("Documento já cadastrado");
        }

        clienteMapper.updateEntity(dto, cliente);

        return clienteMapper.toResponseDTO(clienteRepository.save(cliente));
    }

    @Transactional
    public void delete(Long id) {
        Cliente cliente = findEntityById(id);

        try {
            clienteRepository.delete(cliente);
            clienteRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            throw new ResourceInUseException(
                    "Cliente possui registros vinculados e não pode ser excluído. Inative o cliente");
        }
    }

    private Cliente findEntityById(Long id) {
        return clienteRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
    }
}
