package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.movimentacaoestoque.filter.MovimentacaoEstoqueFilterDTO;
import br.com.comercioagil.api.dto.movimentacaoestoque.request.CreateMovimentacaoEstoqueDTO;
import br.com.comercioagil.api.dto.movimentacaoestoque.response.MovimentacaoEstoqueResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.MovimentacaoEstoqueMapper;
import br.com.comercioagil.api.model.entity.Fornecedor;
import br.com.comercioagil.api.model.entity.MovimentacaoEstoque;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.MovementType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.AlertaRepository;
import br.com.comercioagil.api.repository.FornecedorRepository;
import br.com.comercioagil.api.repository.MovimentacaoEstoqueRepository;
import br.com.comercioagil.api.repository.ProdutoRepository;
import br.com.comercioagil.api.specification.MovimentacaoEstoqueSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimentacaoEstoqueService {

    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final ProdutoRepository produtoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final MovimentacaoEstoqueMapper movimentacaoEstoqueMapper;
    private final AlertaRepository alertaRepository;

    public MovimentacaoEstoqueService(
            MovimentacaoEstoqueRepository movimentacaoEstoqueRepository,
            ProdutoRepository produtoRepository,
            FornecedorRepository fornecedorRepository,
            MovimentacaoEstoqueMapper movimentacaoEstoqueMapper,
            AlertaRepository alertaRepository) {
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
        this.produtoRepository = produtoRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.movimentacaoEstoqueMapper = movimentacaoEstoqueMapper;
        this.alertaRepository = alertaRepository;
    }

    @Transactional
    public MovimentacaoEstoqueResponseDTO create(CreateMovimentacaoEstoqueDTO dto, Usuario usuario) {
        Produto produto = findProdutoAtivo(dto.produtoId());

        Fornecedor fornecedor = dto.fornecedorId() != null ? findFornecedorAtivo(dto.fornecedorId()) : null;

        atualizarSaldo(produto, dto.tipo(), dto.quantidade());

        MovimentacaoEstoque movimentacao =
                new MovimentacaoEstoque(produto, fornecedor, usuario, dto.tipo(), dto.quantidade());

        MovimentacaoEstoque movimentacaoSalva = movimentacaoEstoqueRepository.saveAndFlush(movimentacao);

        alertaRepository.gerarAlertasReposicao(produto.getId());

        return movimentacaoEstoqueMapper.toResponseDTO(movimentacaoSalva);
    }

    @Transactional(readOnly = true)
    public MovimentacaoEstoqueResponseDTO findById(Long id) {
        MovimentacaoEstoque movimentacao = findEntityById(id);

        return movimentacaoEstoqueMapper.toResponseDTO(movimentacao);
    }

    @Transactional(readOnly = true)
    public Page<MovimentacaoEstoqueResponseDTO> findAll(MovimentacaoEstoqueFilterDTO filtro, Pageable pageable) {
        return movimentacaoEstoqueRepository
                .findAll(MovimentacaoEstoqueSpecification.comFiltros(filtro), pageable)
                .map(movimentacaoEstoqueMapper::toResponseDTO);
    }

    private void atualizarSaldo(Produto produto, MovementType tipo, Integer quantidade) {
        int saldoAtual = produto.getQuantidadeEstoque();

        if (tipo == MovementType.ENTRADA) {
            produto.setQuantidadeEstoque(saldoAtual + quantidade);
            return;
        }

        if (quantidade > saldoAtual) {
            throw new BusinessException("Saldo insuficiente. Estoque atual: " + saldoAtual);
        }

        produto.setQuantidadeEstoque(saldoAtual - quantidade);
    }

    private Produto findProdutoAtivo(Long id) {
        Produto produto = produtoRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));

        if (produto.getStatus() == Status.INATIVO) {
            throw new BusinessException("O produto informado está inativo");
        }

        return produto;
    }

    private Fornecedor findFornecedorAtivo(Long id) {
        Fornecedor fornecedor = fornecedorRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fornecedor não encontrado"));

        if (fornecedor.getStatus() == Status.INATIVO) {
            throw new BusinessException("O fornecedor informado está inativo");
        }

        return fornecedor;
    }

    private MovimentacaoEstoque findEntityById(Long id) {
        return movimentacaoEstoqueRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimentação de estoque não encontrada"));
    }
}
