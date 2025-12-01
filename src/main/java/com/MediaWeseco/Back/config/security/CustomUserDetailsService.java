package com.MediaWeseco.Back.config.security;

import com.MediaWeseco.Back.models.Usuario;
import com.MediaWeseco.Back.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {

        // Búsqueda híbrida: Intenta por Email, si falla, intenta por Username
        Usuario usuario = usuarioRepository.findByEmail(identifier)
                .or(() -> usuarioRepository.findByUsername(identifier))
                .orElseThrow(
                        () -> new UsernameNotFoundException("Usuario no encontrado con credencial: " + identifier));

        // Convertimos la entidad de BD al objeto de seguridad definido
        return UserDetailsImpl.build(usuario);
    }
}