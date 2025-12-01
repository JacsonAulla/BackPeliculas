package com.MediaWeseco.Back.service;

import com.MediaWeseco.Back.models.Contenido;
import com.MediaWeseco.Back.models.Suscripcion;
import com.MediaWeseco.Back.repository.BibliotecaRepository;
import com.MediaWeseco.Back.repository.ContenidoRepository;
import com.MediaWeseco.Back.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccessService {

    private final BibliotecaRepository bibliotecaRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final ContenidoRepository contenidoRepository;

    public boolean tieneAcceso(Long usuarioId, Long contenidoId) {
        // 1. ¿Es contenido gratis (Precio 0)? -> Acceso concedido
        // (Opcional, depende de tu modelo de negocio. A veces gratis = requiere
        // suscripción igual)
        Contenido contenido = contenidoRepository.findById(contenidoId).orElseThrow();
        if (contenido.getPrecio() != null && contenido.getPrecio().compareTo(BigDecimal.ZERO) == 0) {
            // Si quieres que lo gratis sea accesible sin suscripción:
            // return true;

            // Si lo gratis requiere suscripción (estilo Netflix):
            // Pasamos a verificar suscripción.
        }

        // 2. ¿Lo compró y está en su biblioteca? -> Acceso concedido
        if (bibliotecaRepository.existsByUsuarioIdAndContenidoId(usuarioId, contenidoId)) {
            return true;
        }

        // 3. ¿Tiene una suscripción activa y vigente? -> Acceso concedido
        Optional<Suscripcion> sus = suscripcionRepository.findActiveSubscription(usuarioId);
        return sus.isPresent(); // Si existe una activa, puede ver TODO.
    }
}