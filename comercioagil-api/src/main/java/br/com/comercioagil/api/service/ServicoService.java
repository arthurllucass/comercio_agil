package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.servico.filter.ServicoFilterDTO;
import br.com.comercioagil.api.dto.servico.request.CreateServicoDTO;
import br.com.comercioagil.api.dto.servico.request.UpdateServicoDTO;
import br.com.comercioagil.api.dto.servico.response.ServicoResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.ServicoMapper;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Servico;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.ServicoRepository;
import br.com.comercioagil.api.specification.ServicoSpecification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ServicoMapper servicoMapper;

    public ServicoService(
            ServicoRepository servicoRepository, CategoriaRepository categoriaRepository, ServicoMapper servicoMapper) {
        this.servicoRepository = servicoRepository;
        this.categoriaRepository = categoriaRepository;
        this.servicoMapper = servicoMapper;
    }

    @Transactional(readOnly = true)
    public Page<ServicoResponseDTO> findAll(ServicoFilterDTO filtro, Pageable pageable) {
        return servicoRepository
                .findAll(ServicoSpecification.comFiltros(filtro), pageable)
                .map(servicoMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ServicoResponseDTO findById(Long id) {
        return servicoMapper.toResponseDTO(findEntityById(id));
    }

    @Transactional
    public ServicoResponseDTO create(CreateServicoDTO dto) {
        Categoria categoria = findCategoriaDeServico(dto.categoriaId());

        Servico servico = servicoMapper.toEntity(dto);
        servico.setCategoria(categoria);

        return servicoMapper.toResponseDTO(servicoRepository.save(servico));
    }

    @Transactional
    public ServicoResponseDTO update(Long id, UpdateServicoDTO dto) {
        Servico servico = findEntityById(id);

        if (!servico.getCategoria().getId().equals(dto.categoriaId())) {
            servico.setCategoria(findCategoriaDeServico(dto.categoriaId()));
        }

        servicoMapper.updateEntity(dto, servico);

        return servicoMapper.toResponseDTO(servicoRepository.save(servico));
    }

    @Transactional
    public void delete(Long id) {
        Servico servico = findEntityById(id);

        try {
            servicoRepository.delete(servico);
            servicoRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            throw new ResourceInUseException(
                    "Serviço possui registros vinculados e não pode ser excluído. Inative o serviço");
        }
    }

    private Servico findEntityById(Long id) {
        return servicoRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado"));
    }

    private Categoria findCategoriaDeServico(Long categoriaId) {
        Categoria categoria = categoriaRepository
                .findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (categoria.getTipo() != CategoryType.SERVICO) {
            throw new BusinessException("A categoria informada não é do tipo serviço");
        }

        if (categoria.getStatus() != Status.ATIVO) {
            throw new BusinessException("Não é permitido vincular serviços a categorias inativas");
        }

        return categoria;
    }
}
