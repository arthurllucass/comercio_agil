package br.com.comercioagil.api.model.enums;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum UserRole {
    ADMIN("administrador"),
    OPERADOR("operador");

    private String descricao;

    UserRole(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {

        if (this == UserRole.ADMIN)
            return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_OPERADOR"));

        return List.of(new SimpleGrantedAuthority("ROLE_OPERADOR"));
    }
}
