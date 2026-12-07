package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.movimentacaoestoque.request.CreateMovimentacaoEstoqueDTO;
import br.com.comercioagil.api.dto.venda.filter.VendaFilterDTO;
import br.com.comercioagil.api.dto.venda.request.CreateItemVendaDTO;
import br.com.comercioagil.api.dto.venda.request.CreateVendaDTO;
import br.com.comercioagil.api.dto.venda.request.UpdatePagamentoVendaDTO;
import br.com.comercioagil.api.dto.venda.response.VendaResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.VendaMapper;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.model.entity.ItemVenda;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.entity.Servico;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.entity.Venda;
import br.com.comercioagil.api.model.enums.MovementType;
import br.com.comercioagil.api.model.enums.SaleStatus;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.ClienteRepository;
import br.com.comercioagil.api.repository.ProdutoRepository;
import br.com.comercioagil.api.repository.ServicoRepository;
import br.com.comercioagil.api.repository.VendaRepository;
import br.com.comercioagil.api.specification.VendaSpecification;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final ServicoRepository servicoRepository;
    private final MovimentacaoEstoqueService movimentacaoEstoqueService;
    private final VendaMapper vendaMapper;

    public VendaService(
            VendaRepository vendaRepository,
            ClienteRepository clienteRepository,
            ProdutoRepository produtoRepository,
            ServicoRepository servicoRepository,
            MovimentacaoEstoqueService movimentacaoEstoqueService,
            VendaMapper vendaMapper) {
        this.vendaRepository = vendaRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.servicoRepository = servicoRepository;
        this.movimentacaoEstoqueService = movimentacaoEstoqueService;
        this.vendaMapper = vendaMapper;
    }

    @Transactional
    public VendaResponseDTO create(CreateVendaDTO dto, Usuario usuario) {
        Cliente cliente = findClienteAtivo(dto.clienteId());

        Venda venda = new Venda(cliente, usuario, dto.statusPagamento());

        for (CreateItemVendaDTO itemDTO : dto.itens()) {
            venda.adicionarItem(criarItem(itemDTO));
        }

        venda.setValorTotal(calcularTotal(venda));

        for (ItemVenda item : venda.getItens()) {
            if (item.getProduto() != null) {
                baixarEstoque(item.getProduto(), item.getQuantidade(), usuario);
            }
        }

        Venda vendaSalva = vendaRepository.save(venda);

        return vendaMapper.toResponseDTO(vendaSalva);
    }

    @Transactional(readOnly = true)
    public VendaResponseDTO findById(Long id) {
        Venda venda = findVenda(id);

        return vendaMapper.toResponseDTO(venda);
    }

    @Transactional(readOnly = true)
    public Page<VendaResponseDTO> findAll(VendaFilterDTO filtro, Pageable pageable) {
        return vendaRepository
                .findAll(VendaSpecification.comFiltros(filtro), pageable)
                .map(vendaMapper::toResponseDTO);
    }

    @Transactional
    public VendaResponseDTO updatePagamento(Long id, UpdatePagamentoVendaDTO dto) {
        Venda venda = findVenda(id);

        if (venda.getStatus() == SaleStatus.CANCELADA) {
            throw new BusinessException("Não é possível alterar o pagamento de uma venda cancelada");
        }

        venda.setStatusPagamento(dto.statusPagamento());

        return vendaMapper.toResponseDTO(venda);
    }

    @Transactional
    public VendaResponseDTO cancelar(Long id) {
        Venda venda = findVenda(id);

        if (venda.getStatus() == SaleStatus.CANCELADA) {
            throw new BusinessException("A venda já está cancelada");
        }

        venda.setStatus(SaleStatus.CANCELADA);

        return vendaMapper.toResponseDTO(venda);
    }

    private Venda findVenda(Long id) {
        return vendaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada"));
    }

    private ItemVenda criarItem(CreateItemVendaDTO dto) {
        boolean temProduto = dto.produtoId() != null;
        boolean temServico = dto.servicoId() != null;

        if (temProduto == temServico) {
            throw new BusinessException("Informe um produto ou um serviço em cada item");
        }

        if (temProduto) {
            Produto produto = findProdutoAtivo(dto.produtoId());
            return new ItemVenda(
                    produto,
                    null,
                    dto.quantidade(),
                    produto.getPreco(),
                    calcularSubtotal(produto.getPreco(), dto.quantidade()));
        }

        Servico servico = findServicoAtivo(dto.servicoId());
        return new ItemVenda(
                null,
                servico,
                dto.quantidade(),
                servico.getPreco(),
                calcularSubtotal(servico.getPreco(), dto.quantidade()));
    }

    private BigDecimal calcularSubtotal(BigDecimal precoUnitario, Integer quantidade) {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    private BigDecimal calcularTotal(Venda venda) {
        return venda.getItens().stream().map(ItemVenda::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void baixarEstoque(Produto produto, Integer quantidade, Usuario usuario) {
        CreateMovimentacaoEstoqueDTO saida =
                new CreateMovimentacaoEstoqueDTO(produto.getId(), null, MovementType.SAIDA, quantidade);

        try {
            movimentacaoEstoqueService.create(saida, usuario);
        } catch (BusinessException e) {
            throw new BusinessException(produto.getNome() + ": " + e.getMessage());
        }
    }

    private Cliente findClienteAtivo(Long id) {
        Cliente cliente = clienteRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));

        if (cliente.getStatus() == Status.INATIVO) {
            throw new BusinessException("O cliente informado está inativo");
        }

        return cliente;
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

    private Servico findServicoAtivo(Long id) {
        Servico servico = servicoRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado"));

        if (servico.getStatus() == Status.INATIVO) {
            throw new BusinessException("O serviço informado está inativo");
        }

        return servico;
    }
}
