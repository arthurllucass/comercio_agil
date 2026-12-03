
package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.movimentacaoestoque.request.CreateMovimentacaoEstoqueDTO;
import br.com.comercioagil.api.dto.movimentacaoestoque.response.MovimentacaoEstoqueResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.MovimentacaoEstoqueMapper;
import br.com.comercioagil.api.model.entity.Fornecedor;
import br.com.comercioagil.api.model.entity.MovimentacaoEstoque;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.repository.FornecedorRepository;
import br.com.comercioagil.api.repository.MovimentacaoEstoqueRepository;
import br.com.comercioagil.api.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.comercioagil.api.dto.movimentacaoestoque.filter.MovimentacaoEstoqueFilterDTO;
import br.com.comercioagil.api.specification.MovimentacaoEstoqueSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@Service
public class MovimentacaoEstoqueService {

    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final ProdutoRepository produtoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final MovimentacaoEstoqueMapper movimentacaoEstoqueMapper;

    public MovimentacaoEstoqueService(
            MovimentacaoEstoqueRepository movimentacaoEstoqueRepository,
            ProdutoRepository produtoRepository,
            FornecedorRepository fornecedorRepository,
            MovimentacaoEstoqueMapper movimentacaoEstoqueMapper) {
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
        this.produtoRepository = produtoRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.movimentacaoEstoqueMapper = movimentacaoEstoqueMapper;
    }

    private Produto findProdutoById(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não encontrado"));
    }

    private Fornecedor findFornecedorById(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fornecedor não encontrado"));
    }

    private MovimentacaoEstoque findEntityById(Long id) {
        return movimentacaoEstoqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movimentação de estoque não encontrada"));
    }

    @Transactional
    public MovimentacaoEstoqueResponseDTO create(
            CreateMovimentacaoEstoqueDTO dto,
            Usuario usuario) {

        Produto produto = findProdutoById(dto.produtoId());

        Fornecedor fornecedor = dto.fornecedorId() != null
                ? findFornecedorById(dto.fornecedorId())
                : null;

        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque(
                produto,
                fornecedor,
                usuario,
                dto.tipo(),
                dto.quantidade());

        MovimentacaoEstoque movimentacaoSalva = movimentacaoEstoqueRepository.save(movimentacao);

        return movimentacaoEstoqueMapper.toResponseDTO(movimentacaoSalva);
    }

    @Transactional(readOnly = true)
    public MovimentacaoEstoqueResponseDTO findById(Long id) {
        MovimentacaoEstoque movimentacao = findEntityById(id);

        return movimentacaoEstoqueMapper.toResponseDTO(movimentacao);
    }

    @Transactional(readOnly = true)
    public Page<MovimentacaoEstoqueResponseDTO> findAll(
            MovimentacaoEstoqueFilterDTO filtro,
            Pageable pageable) {

        Specification<MovimentacaoEstoque> specification = MovimentacaoEstoqueSpecification.comFiltros(filtro);

        Page<MovimentacaoEstoque> movimentacoes = movimentacaoEstoqueRepository.findAll(specification, pageable);

        return movimentacoes.map(movimentacaoEstoqueMapper::toResponseDTO);
    }
}
