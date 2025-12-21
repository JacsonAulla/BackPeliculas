package com.MediaWeseco.Back.service.impl;

import com.MediaWeseco.Back.dtos.canales.CanalCardDto;
import com.MediaWeseco.Back.dtos.canales.CanalGuardarDto;
import com.MediaWeseco.Back.dtos.canales.CanalPlayerDto;
import com.MediaWeseco.Back.models.Canal;
import com.MediaWeseco.Back.models.Genero;
import com.MediaWeseco.Back.models.TipoContenido;
import com.MediaWeseco.Back.repository.CanalRepository;
import com.MediaWeseco.Back.repository.ContenidoRepository;
import com.MediaWeseco.Back.repository.GeneroRepository;
import com.MediaWeseco.Back.repository.TipoContenidoRepository;
import com.MediaWeseco.Back.service.CanalService;
import com.MediaWeseco.Back.utils.SlugUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CanalServiceImpl implements CanalService {

    private final CanalRepository canalRepository;
    private final TipoContenidoRepository tipoContenidoRepository;
    private final GeneroRepository generoRepository;
    private final ContenidoRepository contenidoRepository;

    @Override
    @Transactional
    public void guardar(CanalGuardarDto dto) {
        String slug = SlugUtils.toSlug(dto.getTitulo());

        if (contenidoRepository.existsBySlug(slug))
            throw new RuntimeException("Ya existe contenido con ese título.");

        TipoContenido tipo = tipoContenidoRepository.findByNombre("CANAL")
                .orElseThrow(() -> new RuntimeException("Falta tipo CANAL en BD"));

        List<Genero> generos = generoRepository.findAllById(dto.getGeneroIds());

        Canal c = new Canal();
        c.setTitulo(dto.getTitulo());
        c.setSlug(slug);
        c.setDescripcion(dto.getDescripcion());
        c.setImgPoster(dto.getImgPoster());
        c.setImgBanner(dto.getImgBanner());
        c.setEstaActivo(true);
        c.setTipoContenido(tipo);
        c.setGeneros(new HashSet<>(generos));

        // Específico Canal
        c.setUrlStream(dto.getUrlStream());
        c.setTipoTransmision(dto.getTipoTransmision() != null ? dto.getTipoTransmision() : "HLS");
        c.setPais(dto.getPais());

        canalRepository.save(c);
    }

    @Override
    public List<CanalPlayerDto> listarTodoAdmin() {
        // Para la tabla admin, reusamos CanalPlayerDto porque tiene los campos que
        // necesitamos
        return canalRepository.findAll().stream().map(c -> {
            List<String> generos = c.getGeneros().stream().map(Genero::getNombre).collect(Collectors.toList());
            return CanalPlayerDto.builder()
                    .id(c.getId())
                    .titulo(c.getTitulo())
                    .pais(c.getPais())
                    .urlStream(c.getUrlStream())
                    .generosNombres(generos)
                    .estaActivo(c.getEstaActivo())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public CanalGuardarDto obtenerParaEditar(Long id) {
        Canal c = canalRepository.findById(id).orElseThrow(() -> new RuntimeException("No existe"));
        Set<Integer> gIds = c.getGeneros().stream().map(Genero::getId).collect(Collectors.toSet());

        // Asumiendo que CanalGuardarDto tiene @Builder
        CanalGuardarDto dto = new CanalGuardarDto();
        dto.setTitulo(c.getTitulo());
        dto.setDescripcion(c.getDescripcion());
        dto.setImgPoster(c.getImgPoster());
        dto.setImgBanner(c.getImgBanner());
        dto.setUrlStream(c.getUrlStream());
        dto.setTipoTransmision(c.getTipoTransmision());
        dto.setPais(c.getPais());
        dto.setGeneroIds(gIds);
        return dto;
    }

    @Override
    public void eliminar(Long id) {
        canalRepository.deleteById(id);
    }

    @Override
    public List<CanalCardDto> listarParaHome() {
        return canalRepository.findByEstaActivoTrue().stream()
                .map(c -> CanalCardDto.builder()
                        .id(c.getId())
                        .titulo(c.getTitulo())
                        .imgPoster(c.getImgPoster())
                        .slug(c.getSlug())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public CanalPlayerDto obtenerPorSlug(String slug) {
        Canal c = canalRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Canal no encontrado"));

        List<String> generos = c.getGeneros().stream().map(Genero::getNombre).collect(Collectors.toList());

        return CanalPlayerDto.builder()
                .id(c.getId())
                .titulo(c.getTitulo())
                .slug(c.getSlug())
                .descripcion(c.getDescripcion())
                .urlStream(c.getUrlStream())
                .tipoTransmision(c.getTipoTransmision())
                .pais(c.getPais())
                .generosNombres(generos)
                .build();
    }

    @Override
    @Transactional
    public void actualizar(Long id, CanalGuardarDto dto) {
        Canal c = canalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Canal no encontrado"));

        // Validar cambio de título/slug
        if (!c.getTitulo().equals(dto.getTitulo())) {
            String nuevoSlug = SlugUtils.toSlug(dto.getTitulo());
            if (contenidoRepository.existsBySlug(nuevoSlug)) {
                throw new RuntimeException("El título ya existe en otro contenido.");
            }
            c.setSlug(nuevoSlug);
        }

        c.setTitulo(dto.getTitulo());
        c.setDescripcion(dto.getDescripcion());
        c.setImgPoster(dto.getImgPoster());
        c.setImgBanner(dto.getImgBanner());
        c.setUrlStream(dto.getUrlStream());
        c.setTipoTransmision(dto.getTipoTransmision());
        c.setPais(dto.getPais());

        // Actualizar géneros
        List<Genero> generos = generoRepository.findAllById(dto.getGeneroIds());
        c.setGeneros(new HashSet<>(generos));

        canalRepository.save(c);
    }

    @Override
    public void cambiarEstado(Long id) {
        Canal c = canalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Canal no encontrado"));

        // Invertir el estado (Si es true -> false, Si es false -> true)
        c.setEstaActivo(!c.getEstaActivo());

        canalRepository.save(c);
    }
}