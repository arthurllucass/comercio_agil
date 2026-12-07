package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.fornecedor.filter.FornecedorFilterDTO;
import br.com.comercioagil.api.dto.fornecedor.request.CreateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.request.UpdateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.response.FornecedorResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.FornecedorMapper;
import br.com.comercioagil.api.model.entity.Fornecedor;
import br.com.comercioagil.api.repository.FornecedorRepository;
import br.com.comercioagil.api.specification.FornecedorSpecification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final FornecedorMapper fornecedorMapper;

    public FornecedorService(FornecedorRepository fornecedorRepository, FornecedorMapper fornecedorMapper) {
        this.fornecedorRepository = fornecedorRepository;
        this.fornecedorMapper = fornecedorMapper;
    }

    @Transactional(readOnly = true)
    public Page<FornecedorResponseDTO> findAll(FornecedorFilterDTO filtro, Pageable pageable) {
        return fornecedorRepository
                .findAll(FornecedorSpecification.comFiltros(filtro), pageable)
                .map(fornecedorMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public FornecedorResponseDTO findById(Long id) {
        return fornecedorMapper.toResponseDTO(findEntityById(id));
    }

    @Transactional
    public FornecedorResponseDTO create(CreateFornecedorDTO dto) {
        if (fornecedorRepository.existsByCnpj(dto.cnpj())) {
            throw new ResourceAlreadyExistsException("CNPJ já cadastrado");
        }

        Fornecedor fornecedor = fornecedorMapper.toEntity(dto);

        return fornecedorMapper.toResponseDTO(fornecedorRepository.save(fornecedor));
    }

    @Transactional
    public FornecedorResponseDTO update(Long id, UpdateFornecedorDTO dto) {
        Fornecedor fornecedor = findEntityById(id);

        if (fornecedorRepository.existsByCnpjAndIdNot(dto.cnpj(), id)) {
            throw new ResourceAlreadyExistsException("CNPJ já cadastrado");
        }

        fornecedorMapper.updateEntity(dto, fornecedor);

        return fornecedorMapper.toResponseDTO(fornecedorRepository.save(fornecedor));
    }

    @Transactional
    public void delete(Long id) {
        Fornecedor fornecedor = findEntityById(id);

        try {
            fornecedorRepository.delete(fornecedor);
            fornecedorRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            throw new ResourceInUseException(
                    "Fornecedor possui registros vinculados e não pode ser excluído. Inative o fornecedor");
        }
    }

    private Fornecedor findEntityById(Long id) {
        return fornecedorRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fornecedor não encontrado"));
    }
}
