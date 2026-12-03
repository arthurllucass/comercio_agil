package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.produto.filter.ProdutoFilterDTO;
import br.com.comercioagil.api.dto.produto.request.CreateProdutoDTO;
import br.com.comercioagil.api.dto.produto.request.UpdateProdutoDTO;
import br.com.comercioagil.api.dto.produto.response.ProdutoResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.ProdutoMapper;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.ProdutoRepository;
import br.com.comercioagil.api.specification.ProdutoSpecification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProdutoMapper produtoMapper;

    public ProdutoService(
            ProdutoRepository produtoRepository, CategoriaRepository categoriaRepository, ProdutoMapper produtoMapper) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.produtoMapper = produtoMapper;
    }

    @Transactional
    public ProdutoResponseDTO criar(CreateProdutoDTO dto) {
        Categoria categoria = buscarCategoriaProduto(dto.categoriaId());

        Produto produto = produtoMapper.toEntity(dto);
        produto.setCategoria(categoria);

        Produto produtoSalvo = produtoRepository.save(produto);

        return produtoMapper.toResponseDTO(produtoSalvo);
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> listar(ProdutoFilterDTO filtro, Pageable pageable) {

        return produtoRepository
                .findAll(ProdutoSpecification.comFiltros(filtro), pageable)
                .map(produtoMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        Produto produto = buscarProduto(id);

        return produtoMapper.toResponseDTO(produto);
    }

    @Transactional
    public ProdutoResponseDTO atualizar(Long id, UpdateProdutoDTO dto) {
        Produto produto = buscarProduto(id);
        Categoria categoria = buscarCategoriaProduto(dto.categoriaId());

        produto.setNome(dto.nome());
        produto.setDescricao(dto.descricao());
        produto.setPreco(dto.preco());
        produto.setQuantidadeEstoque(dto.quantidadeEstoque());
        produto.setEstoqueMinimo(dto.estoqueMinimo());
        produto.setCategoria(categoria);
        produto.setStatus(dto.status());

        return produtoMapper.toResponseDTO(produtoRepository.save(produto));
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarProduto(id);

        try {
            produtoRepository.delete(produto);
            produtoRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResourceInUseException(
                    "Produto possui registros vinculados e não pode ser excluído. Inative o produto.");
        }
    }

    private Produto buscarProduto(Long id) {
        return produtoRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));
    }

    private Categoria buscarCategoriaProduto(Long categoriaId) {
        Categoria categoria = categoriaRepository
                .findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (categoria.getTipo() != CategoryType.PRODUTO) {
            throw new ResourceNotFoundException("A categoria informada não pertence ao tipo PRODUTO");
        }

        return categoria;
    }
}
