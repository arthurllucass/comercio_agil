package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.produto.filter.ProdutoFilterDTO;
import br.com.comercioagil.api.dto.produto.request.CreateProdutoDTO;
import br.com.comercioagil.api.dto.produto.request.UpdateProdutoDTO;
import br.com.comercioagil.api.dto.produto.response.ProdutoResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.ProdutoMapper;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.AlertaRepository;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.MovimentacaoEstoqueRepository;
import br.com.comercioagil.api.repository.ProdutoRepository;
import br.com.comercioagil.api.specification.ProdutoSpecification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoService {

    private static final String NOME_DUPLICADO = "Já existe um produto com esse nome";

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final AlertaRepository alertaRepository;
    private final ProdutoMapper produtoMapper;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository,
            MovimentacaoEstoqueRepository movimentacaoEstoqueRepository,
            AlertaRepository alertaRepository,
            ProdutoMapper produtoMapper) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
        this.alertaRepository = alertaRepository;
        this.produtoMapper = produtoMapper;
    }

    @Transactional
    public ProdutoResponseDTO create(CreateProdutoDTO dto) {
        if (produtoRepository.existsByNomeIgnoreCase(dto.nome().trim())) {
            throw new ResourceAlreadyExistsException(NOME_DUPLICADO);
        }

        Categoria categoria = findCategoriaValida(dto.categoriaId());

        Produto produto = produtoMapper.toEntity(dto);
        produto.setCategoria(categoria);

        Produto produtoSalvo = produtoRepository.saveAndFlush(produto);
        alertaRepository.gerarAlertasReposicao(produtoSalvo.getId());

        return produtoMapper.toResponseDTO(produtoSalvo);
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> findAll(ProdutoFilterDTO filtro, Pageable pageable) {
        return produtoRepository
                .findAll(ProdutoSpecification.comFiltros(filtro), pageable)
                .map(produtoMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO findById(Long id) {
        Produto produto = findEntityById(id);

        return produtoMapper.toResponseDTO(produto);
    }

    @Transactional
    public ProdutoResponseDTO update(Long id, UpdateProdutoDTO dto) {
        Produto produto = findEntityById(id);

        if (produtoRepository.existsByNomeIgnoreCaseAndIdNot(dto.nome().trim(), id)) {
            throw new ResourceAlreadyExistsException(NOME_DUPLICADO);
        }

        if (!produto.getQuantidadeEstoque().equals(dto.quantidadeEstoque())
                && movimentacaoEstoqueRepository.existsByProdutoId(id)) {
            throw new BusinessException(
                    "O produto já possui movimentações. Altere a quantidade em estoque por uma movimentação");
        }

        if (!produto.getCategoria().getId().equals(dto.categoriaId())) {
            Categoria novaCategoria = findCategoriaValida(dto.categoriaId());
            produto.setCategoria(novaCategoria);
        }

        produtoMapper.updateEntity(dto, produto);

        Produto produtoSalvo = produtoRepository.saveAndFlush(produto);
        alertaRepository.gerarAlertasReposicao(produtoSalvo.getId());

        return produtoMapper.toResponseDTO(produtoSalvo);
    }

    @Transactional
    public void delete(Long id) {
        Produto produto = findEntityById(id);

        try {
            alertaRepository.deleteByProdutoId(id);
            produtoRepository.delete(produto);
            produtoRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResourceInUseException(
                    "Produto possui registros vinculados e não pode ser excluído. Inative o produto");
        }
    }

    private Produto findEntityById(Long id) {
        return produtoRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));
    }

    private Categoria findCategoriaValida(Long categoriaId) {
        Categoria categoria = categoriaRepository
                .findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (categoria.getTipo() != CategoryType.PRODUTO) {
            throw new BusinessException("A categoria informada não é do tipo produto");
        }

        if (categoria.getStatus() != Status.ATIVO) {
            throw new BusinessException("A categoria informada está inativa");
        }

        return categoria;
    }
}
