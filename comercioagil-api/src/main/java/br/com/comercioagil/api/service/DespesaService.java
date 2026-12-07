package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.despesa.filter.DespesaFilterDTO;
import br.com.comercioagil.api.dto.despesa.request.CreateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.request.UpdateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.response.DespesaResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.DespesaMapper;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Despesa;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.DespesaRepository;
import br.com.comercioagil.api.specification.DespesaSpecification;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DespesaService {

    private final DespesaRepository despesaRepository;
    private final CategoriaRepository categoriaRepository;
    private final DespesaMapper despesaMapper;

    public DespesaService(
            DespesaRepository despesaRepository, CategoriaRepository categoriaRepository, DespesaMapper despesaMapper) {
        this.despesaRepository = despesaRepository;
        this.categoriaRepository = categoriaRepository;
        this.despesaMapper = despesaMapper;
    }

    @Transactional(readOnly = true)
    public Page<DespesaResponseDTO> findAll(DespesaFilterDTO filtro, Pageable pageable) {
        return despesaRepository
                .findAll(DespesaSpecification.comFiltros(filtro), pageable)
                .map(despesaMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public DespesaResponseDTO findById(Long id) {
        return despesaMapper.toResponseDTO(findEntityById(id));
    }

    @Transactional
    public DespesaResponseDTO create(CreateDespesaDTO dto, Usuario usuario) {
        validarPagamento(dto.statusPagamento(), dto.dataDespesa(), dto.dataPagamento());
        Categoria categoria = findCategoriaDeDespesa(dto.categoriaId());

        Despesa despesa = despesaMapper.toEntity(dto);
        despesa.setCategoria(categoria);
        despesa.setUsuario(usuario);

        return despesaMapper.toResponseDTO(despesaRepository.save(despesa));
    }

    @Transactional
    public DespesaResponseDTO update(Long id, UpdateDespesaDTO dto) {
        Despesa despesa = findEntityById(id);
        validarPagamento(dto.statusPagamento(), dto.dataDespesa(), dto.dataPagamento());

        if (!despesa.getCategoria().getId().equals(dto.categoriaId())) {
            despesa.setCategoria(findCategoriaDeDespesa(dto.categoriaId()));
        }

        despesaMapper.updateEntity(dto, despesa);

        return despesaMapper.toResponseDTO(despesaRepository.save(despesa));
    }

    @Transactional
    public void delete(Long id) {
        Despesa despesa = findEntityById(id);

        try {
            despesaRepository.delete(despesa);
            despesaRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            throw new ResourceInUseException("Despesa possui registros vinculados e não pode ser excluída");
        }
    }

    private Despesa findEntityById(Long id) {
        return despesaRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Despesa não encontrada"));
    }

    private Categoria findCategoriaDeDespesa(Long categoriaId) {
        Categoria categoria = categoriaRepository
                .findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (categoria.getTipo() != CategoryType.DESPESA) {
            throw new BusinessException("A categoria informada não é do tipo despesa");
        }

        if (categoria.getStatus() != Status.ATIVO) {
            throw new BusinessException("A categoria informada está inativa");
        }

        return categoria;
    }

    private void validarPagamento(PaymentStatus statusPagamento, LocalDate dataDespesa, LocalDate dataPagamento) {
        if (statusPagamento == PaymentStatus.PAGO && dataPagamento == null) {
            throw new BusinessException("Informe a data de pagamento da despesa paga");
        }

        if (statusPagamento == PaymentStatus.PENDENTE && dataPagamento != null) {
            throw new BusinessException("Despesa pendente não pode ter data de pagamento");
        }

        if (dataPagamento != null && dataPagamento.isBefore(dataDespesa)) {
            throw new BusinessException("A data de pagamento não pode ser anterior à data da despesa");
        }

        if (dataPagamento != null && dataPagamento.isAfter(LocalDate.now())) {
            throw new BusinessException("A data de pagamento não pode ser posterior à data de hoje");
        }
    }
}
