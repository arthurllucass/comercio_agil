
package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.categoria.filter.CategoriaFilterDTO;
import br.com.comercioagil.api.dto.categoria.request.CreateCategoriaDTO;
import br.com.comercioagil.api.dto.categoria.request.UpdateCategoriaDTO;
import br.com.comercioagil.api.dto.categoria.response.CategoriaResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.CategoriaMapper;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.specification.CategoriaSpecification;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaService(
            CategoriaMapper categoriaMapper,
            CategoriaRepository categoriaRepository) {
        this.categoriaMapper = categoriaMapper;
        this.categoriaRepository = categoriaRepository;
    }

    private Categoria findEntityById(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com ID: " + id));
    }

    @Transactional
    public CategoriaResponseDTO create(CreateCategoriaDTO dto) {

        boolean existe = categoriaRepository.existsByNomeAndTipo(
                dto.nome(),
                dto.tipo());

        if (existe) {
            throw new ResourceAlreadyExistsException(
                    "Já existe uma categoria com esse nome e tipo.");
        }

        Categoria categoria = categoriaMapper.toEntity(dto);

        Categoria categoriaSalva = categoriaRepository.save(categoria);

        return categoriaMapper.toResponseDTO(categoriaSalva);
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO findById(Long id) {
        Categoria categoria = findEntityById(id);

        return categoriaMapper.toResponseDTO(categoria);
    }

    @Transactional(readOnly = true)
    public Page<CategoriaResponseDTO> findAll(
            CategoriaFilterDTO filtro,
            Pageable pageable) {

        Specification<Categoria> specification = CategoriaSpecification.comFiltros(filtro);

        Page<Categoria> categorias = categoriaRepository.findAll(
                specification,
                pageable);

        return categorias.map(categoriaMapper::toResponseDTO);
    }

    @Transactional
    public CategoriaResponseDTO update(Long id, UpdateCategoriaDTO dto) {

        Categoria categoria = findEntityById(id);

        boolean existe = categoriaRepository.existsByNomeAndTipoAndIdNot(
                dto.nome(),
                dto.tipo(),
                id);

        if (existe) {
            throw new ResourceAlreadyExistsException(
                    "Já existe uma categoria com esse nome e tipo.");
        }

        categoriaMapper.updateEntity(dto, categoria);

        Categoria categoriaAtualizada = categoriaRepository.save(categoria);

        return categoriaMapper.toResponseDTO(categoriaAtualizada);
    }

    @Transactional
    public void delete(Long id) {

        Categoria categoria = findEntityById(id);

        try {
            categoriaRepository.delete(categoria);
            categoriaRepository.flush();

        } catch (DataIntegrityViolationException exception) {
            throw new ResourceInUseException(
                    "Categoria possui registros vinculados e não pode ser excluída. Inative a categoria");
        }
    }
}
