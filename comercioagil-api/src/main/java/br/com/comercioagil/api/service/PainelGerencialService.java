package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.painelgerencial.filter.PainelGerencialFilterDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.PainelGerencialResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.repository.PainelGerencialRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PainelGerencialService {

    private final PainelGerencialRepository painelGerencialRepository;

    public PainelGerencialService(PainelGerencialRepository painelGerencialRepository) {
        this.painelGerencialRepository = painelGerencialRepository;
    }

    @Transactional(readOnly = true)
    public PainelGerencialResponseDTO consultar(PainelGerencialFilterDTO filtro) {
        if (filtro.dataInicio().isAfter(filtro.dataFim())) {
            throw new BusinessException("A data inicial não pode ser posterior à data final");
        }

        LocalDateTime inicio = filtro.dataInicio().atStartOfDay();
        LocalDateTime fimExclusivo = filtro.dataFim().plusDays(1).atStartOfDay();

        return new PainelGerencialResponseDTO(
                painelGerencialRepository.somarFaturamento(inicio, fimExclusivo),
                painelGerencialRepository.somarDespesas(filtro.dataInicio(), filtro.dataFim()),
                painelGerencialRepository.buscarProdutosMaisVendidos(inicio, fimExclusivo),
                painelGerencialRepository.buscarProdutosEstoqueBaixo());
    }
}
