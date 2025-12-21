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
            // 1. Asegurar Roles
            Rol adminRole = rolRepository.findByNombre("ROLE_ADMIN")
                    .orElseGet(() -> rolRepository.save(new Rol(null, "ROLE_ADMIN")));

            if (rolRepository.findByNombre("ROLE_USUARIO").isEmpty()) {
                rolRepository.save(new Rol(null, "ROLE_USUARIO"));
            }

            // 2. BUSCAR O CREAR AL ADMIN
            Optional<Usuario> optionalAdmin = usuarioRepository.findByUsername("admin");
            Usuario adminUser;

            if (optionalAdmin.isPresent()) {
                // Si existe, lo traemos para arreglarlo
                adminUser = optionalAdmin.get();
                System.out.println("ℹ️ El usuario admin ya existía. Actualizando contraseña...");
            } else {
                // Si no existe, creamos uno nuevo
                adminUser = new Usuario();
                adminUser.setUsername("admin");
                adminUser.setEstaActivo(true);
                adminUser.setRoles(new HashSet<>());
                adminUser.getRoles().add(adminRole);

                // Estos campos son obligatorios si actualizaste el modelo
                // Si no los tienes en tu modelo Usuario, borra estas 3 líneas:
                // adminUser.setNombre("Administrador");
                // adminUser.setApellido("Sistema");
                // adminUser.setEmail("admin@admin.com");
            }

            // 3. LA CLAVE DEL ÉXITO: SIEMPRE RE-ENCRIPTAMOS LA CONTRASEÑA
            // Esto sobrescribirá "admin123" plano con el Hash BCrypt correcto
            adminUser.setPassword(passwordEncoder.encode("admin123"));

            usuarioRepository.save(adminUser);
            System.out.println("✅ CONTRASEÑA DE ADMIN ACTUALIZADA Y ENCRIPTADA CORRECTAMENTE");
        };
    }
}