package com.MediaWeseco.Back.config.security;

import com.MediaWeseco.Back.models.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
public class UserDetailsImpl implements UserDetails {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username; // Guardamos el username real de la BD para mostrarlo si hace falta
    private String email; // Este será nuestro identificador principal

    @JsonIgnore
    private String password;

    private Boolean estaActivo; // Para controlar el bloqueo

    private Collection<? extends GrantedAuthority> authorities;

    // Constructor estático: Convierte tu Entidad 'Usuario' en este
    // 'UserDetailsImpl'
    public static UserDetailsImpl build(Usuario usuario) {
        List<GrantedAuthority> authorities = usuario.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getNombre()))
                .collect(Collectors.toList());

        return new UserDetailsImpl(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getPassword(),
                usuario.getEstaActivo(),
                authorities);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email; // Para Spring Security, el "nombre de usuario" principal será el email
    }

    // --- Controles de Estado de Cuenta ---

    @Override
    public boolean isAccountNonExpired() {
        return true; // No tenemos fecha de expiración en BD, siempre true
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // No tenemos lógica de bloqueo por intentos fallidos, siempre true
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // No caducamos contraseñas, siempre true
    }

    @Override
    public boolean isEnabled() {
        return estaActivo; // ESTRICTO: Si en BD es false, el usuario no entra.
    }

    // Getter adicional para recuperar el username real (no el email) si se necesita
    public String getRealUsername() {
        return username;
    }
}