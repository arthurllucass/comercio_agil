package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.alerta.filter.AlertaFilterDTO;
import br.com.comercioagil.api.dto.alerta.response.AlertaResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.AlertaMapper;
import br.com.comercioagil.api.model.entity.Alerta;
import br.com.comercioagil.api.repository.AlertaRepository;
import br.com.comercioagil.api.specification.AlertaSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertaService {

    private final AlertaRepository alertaRepository;
    private final AlertaMapper alertaMapper;

    public AlertaService(AlertaRepository alertaRepository, AlertaMapper alertaMapper) {
        this.alertaRepository = alertaRepository;
        this.alertaMapper = alertaMapper;
    }

    @Transactional(readOnly = true)
    public Page<AlertaResponseDTO> findAll(AlertaFilterDTO filtro, Pageable pageable) {
        return alertaRepository
                .findAll(AlertaSpecification.comFiltros(filtro), pageable)
                .map(alertaMapper::toResponseDTO);
    }

    @Transactional
    public AlertaResponseDTO marcarComoVisualizado(Long id) {
        Alerta alerta = findEntityById(id);
        alerta.setVisualizado(true);

        return alertaMapper.toResponseDTO(alertaRepository.save(alerta));
    }

    private Alerta findEntityById(Long id) {
        return alertaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Alerta não encontrado"));
    }
}
