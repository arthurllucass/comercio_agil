package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.painelgerencial.filter.PainelGerencialFilterDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.PainelGerencialResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.repository.DespesaRepository;
import br.com.comercioagil.api.repository.ProdutoRepository;
import br.com.comercioagil.api.repository.VendaRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PainelGerencialService {

    private final VendaRepository vendaRepository;
    private final DespesaRepository despesaRepository;
    private final ProdutoRepository produtoRepository;

    public PainelGerencialService(
            VendaRepository vendaRepository, DespesaRepository despesaRepository, ProdutoRepository produtoRepository) {
        this.vendaRepository = vendaRepository;
        this.despesaRepository = despesaRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public PainelGerencialResponseDTO consultar(PainelGerencialFilterDTO filtro) {
        LocalDate dataFim = filtro.dataFim() != null ? filtro.dataFim() : LocalDate.now();
        LocalDate dataInicio = filtro.dataInicio() != null ? filtro.dataInicio() : dataFim.withDayOfMonth(1);

        if (dataInicio.isAfter(dataFim)) {
            throw new BusinessException("A data inicial não pode ser posterior à data final");
        }

        return new PainelGerencialResponseDTO(
                vendaRepository.somarFaturamento(dataInicio, dataFim),
                despesaRepository.somarDespesas(dataInicio, dataFim),
                vendaRepository.buscarMaisVendidosPainel(dataInicio, dataFim),
                produtoRepository.buscarEstoqueBaixo());
    }
}
