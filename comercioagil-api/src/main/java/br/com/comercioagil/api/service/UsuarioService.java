package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.usuario.filter.UsuarioFilterDTO;
import br.com.comercioagil.api.dto.usuario.request.CreateUsuarioDTO;
import br.com.comercioagil.api.dto.usuario.request.UpdateUsuarioDTO;
import br.com.comercioagil.api.dto.usuario.response.UsuarioResponseDTO;
import br.com.comercioagil.api.exceptions.InvalidCredentialsException;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.UsuarioMapper;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.repository.UsuarioRepository;
import br.com.comercioagil.api.specification.UsuarioSpecification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            UsuarioMapper usuarioMapper,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponseDTO> findAll(UsuarioFilterDTO filtro, Pageable pageable) {
        return usuarioRepository
                .findAll(UsuarioSpecification.comFiltros(filtro), pageable)
                .map(usuarioMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO findById(Long id) {
        return usuarioMapper.toResponseDTO(findEntityById(id));
    }

    @Transactional
    public UsuarioResponseDTO create(CreateUsuarioDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ResourceAlreadyExistsException("E-mail já cadastrado");
        }

        if (usuarioRepository.existsByCpf(dto.cpf())) {
            throw new ResourceAlreadyExistsException("CPF já cadastrado");
        }

        Usuario usuario = usuarioMapper.toEntity(dto);
        usuario.setSenha(passwordEncoder.encode(dto.senha()));

        return usuarioMapper.toResponseDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponseDTO update(Long id, UpdateUsuarioDTO dto) {
        Usuario usuario = findEntityById(id);

        if (usuarioRepository.existsByEmailAndIdNot(dto.email(), id)) {
            throw new ResourceAlreadyExistsException("E-mail já cadastrado");
        }

        if (usuarioRepository.existsByCpfAndIdNot(dto.cpf(), id)) {
            throw new ResourceAlreadyExistsException("CPF já cadastrado");
        }

        usuarioMapper.updateEntity(dto, usuario);

        return usuarioMapper.toResponseDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public void updatePassword(Long id, String senhaAtual, String novaSenha) {
        Usuario usuario = findEntityById(id);

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new InvalidCredentialsException("Senha atual incorreta");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);

        refreshTokenService.deleteAllByUsuario(usuario);
    }

    @Transactional
    public void resetPasswordByAdmin(Long id, String novaSenha) {
        Usuario usuario = findEntityById(id);

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);

        refreshTokenService.deleteAllByUsuario(usuario);
    }

    @Transactional
    public void delete(Long id) {
        Usuario usuario = findEntityById(id);

        refreshTokenService.deleteAllByUsuario(usuario);

        try {
            usuarioRepository.delete(usuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            throw new ResourceInUseException(
                    "Usuário possui registros vinculados e não pode ser excluído. Inative o usuário");
        }
    }

    private Usuario findEntityById(Long id) {
        return usuarioRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }
}
