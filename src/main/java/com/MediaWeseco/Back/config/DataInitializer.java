package com.MediaWeseco.Back.config;

import com.MediaWeseco.Back.models.Rol;
import com.MediaWeseco.Back.models.Usuario;
import com.MediaWeseco.Back.repository.RolRepository;
import com.MediaWeseco.Back.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initAdminUser() {
        return args -> {
            // 1. Verificar/Crear el ROL 'ROLE_ADMIN'
            // Es importante asegurarse de que el rol exista antes de asignarlo
            Rol adminRole = rolRepository.findByNombre("ROLE_ADMIN")
                    .orElseGet(() -> {
                        Rol nuevoRol = new Rol();
                        nuevoRol.setNombre("ROLE_ADMIN");
                        return rolRepository.save(nuevoRol);
                    });

            // También aseguramos que exista ROLE_USUARIO por si acaso
            if (rolRepository.findByNombre("ROLE_USUARIO").isEmpty()) {
                Rol userRole = new Rol();
                userRole.setNombre("ROLE_USUARIO");
                rolRepository.save(userRole);
            }

            // 2. Verificar si existe el usuario 'admin'
            if (!usuarioRepository.existsByUsername("admin")) {

                Usuario adminUser = new Usuario();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("admin123")); // Tu contraseña maestra
                adminUser.setEstaActivo(true);
                adminUser.setRoles(new HashSet<>());
                adminUser.getRoles().add(adminRole);

                usuarioRepository.save(adminUser);
                System.out.println("✅ USUARIO 'admin' CREADO EN LA NUBE CORRECTAMENTE");
            } else {
                System.out.println("ℹ️ El usuario 'admin' ya existe, no se hizo nada.");
            }
        };
    }
}