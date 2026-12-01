package br.com.comercioagil.api.service;

import org.springframework.stereotype.Service;

import br.com.comercioagil.api.mapper.CategoriaMapper;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.dto.categoria.request.CreateCategoriaDTO;
import br.com.comercioagil.api.dto.categoria.response.CategoriaResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.enums.CategoryType;
import org.springframework.transaction.annotation.Transactional;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import java.util.List;
import java.util.stream.Collectors;
import br.com.comercioagil.api.dto.categoria.request.UpdateCategoriaDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import br.com.comercioagil.api.dto.categoria.filter.CategoriaFilterDTO;
import br.com.comercioagil.api.specification.CategoriaSpecification;
import org.springframework.data.jpa.domain.Specification;

@Service
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaService(CategoriaMapper categoriaMapper, CategoriaRepository categoriaRepository) {
        this.categoriaMapper = categoriaMapper;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public CategoriaResponseDTO cadastrar(CreateCategoriaDTO dto) {
        boolean existe = categoriaRepository.existsByNomeAndTipo(dto.nome(), dto.tipo());
        if (existe) {
            throw new ResourceAlreadyExistsException("Ja existe uma categoria com esse nome e tipo");
        }

        Categoria categoria = new Categoria(dto.nome(), dto.descricao(), dto.tipo());

        Categoria categoriaSalva = categoriaRepository.save(categoria);
        return categoriaMapper.toResponseDTO(categoriaSalva);
    }

    public CategoriaResponseDTO buscarPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com ID: " + id));
        return categoriaMapper.toResponseDTO(categoria);
    }

    public Page<CategoriaResponseDTO> listar(CategoriaFilterDTO filtro, Pageable pageable) {

        int tamanhoPagina = Math.min(pageable.getPageSize(), 100);

        Pageable pageableAjustado = PageRequest.of(
                pageable.getPageNumber(),
                tamanhoPagina,
                pageable.getSort());

        Specification<Categoria> specification = CategoriaSpecification.comFiltros(filtro);

        Page<Categoria> categorias = categoriaRepository.findAll(
                specification,
                pageableAjustado);

        return categorias.map(categoriaMapper::toResponseDTO);
    }

    @Transactional
    public CategoriaResponseDTO atualizar(Long id, UpdateCategoriaDTO dto) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com ID: " + id));

        boolean existe = categoriaRepository.existsByNomeAndTipo(
                dto.nome(),
                dto.tipo());

        if (existe && (!categoria.getNome().equals(dto.nome())
                || categoria.getTipo() != dto.tipo())) {

            throw new ResourceAlreadyExistsException(
                    "Já existe uma categoria com esse nome e tipo.");
        }

        categoria.setNome(dto.nome());
        categoria.setDescricao(dto.descricao());
        categoria.setTipo(dto.tipo());
        categoria.setStatus(dto.status());

        Categoria categoriaAtualizada = categoriaRepository.save(categoria);

        return categoriaMapper.toResponseDTO(categoriaAtualizada);
    }

}
