package com.MediaWeseco.Back.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.MediaWeseco.Back.repository.GeneroRepository;
import com.MediaWeseco.Back.repository.PeliculaRepository;
import com.MediaWeseco.Back.repository.TipoContenidoRepository;
import com.MediaWeseco.Back.service.PeliculaService;
import com.MediaWeseco.Back.utils.SlugUtils;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaResumenAdminDto;
import com.MediaWeseco.Back.models.Genero;
import com.MediaWeseco.Back.models.Pelicula;
import com.MediaWeseco.Back.models.TipoContenido;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaCardDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaDetalleDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaGuardarDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaPlayerDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PeliculaServiceImpl implements PeliculaService {

    private final PeliculaRepository peliculaRepository;
    private final TipoContenidoRepository tipoContenidoRepository;
    private final GeneroRepository generoRepository;

    @Override
    @Transactional
    public PeliculaResumenAdminDto guardar(PeliculaGuardarDto dto) {

        String slugGenerado = SlugUtils.toSlug(dto.getTitulo());

        if (peliculaRepository.existsBySlug(slugGenerado)) {
            throw new RuntimeException("Ya existe una película con el título/URL: " + slugGenerado);
        }

        TipoContenido tipoPelicula = tipoContenidoRepository.findByNombre("PELICULA")
                .orElseThrow(
                        () -> new RuntimeException("Error fatal: No existe el tipo 'PELICULA' en la base de datos."));

        List<Genero> generosEncontrados = generoRepository.findAllById(dto.getGeneroIds());
        if (generosEncontrados.isEmpty()) {
            throw new RuntimeException("Debes asignar al menos un género válido.");
        }

        Pelicula pelicula = new Pelicula();

        pelicula.setTitulo(dto.getTitulo());
        pelicula.setSlug(slugGenerado);
        pelicula.setDescripcion(dto.getDescripcion());
        pelicula.setAnioLanzamiento(dto.getAnioLanzamiento());
        pelicula.setImgPoster(dto.getImgPoster());
        pelicula.setImgBanner(dto.getImgBanner());
        pelicula.setEstaActivo(true);
        pelicula.setTipoContenido(tipoPelicula);

        pelicula.setGeneros(new HashSet<>(generosEncontrados));

        pelicula.setDuracionMinutos(dto.getDuracionMinutos());
        pelicula.setUrlStream(dto.getUrlStream());
        pelicula.setFormatoStream(dto.getFormatoStream() != null ? dto.getFormatoStream() : "HLS");

        Pelicula guardada = peliculaRepository.save(pelicula);
        return mapearAResumenDto(guardada);
    }

    @Override
    @Transactional
    public PeliculaResumenAdminDto actualizar(Long id, PeliculaGuardarDto dto) {
        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Película no encontrada"));
        if (!pelicula.getTitulo().equals(dto.getTitulo())) {
            String nuevoSlug = SlugUtils.toSlug(dto.getTitulo());
            if (peliculaRepository.existsBySlug(nuevoSlug)) {
                throw new RuntimeException("El título genera una URL que ya existe.");
            }
            pelicula.setSlug(nuevoSlug);
        }

        pelicula.setTitulo(dto.getTitulo());
        pelicula.setDescripcion(dto.getDescripcion());
        pelicula.setAnioLanzamiento(dto.getAnioLanzamiento());
        pelicula.setImgPoster(dto.getImgPoster());
        pelicula.setImgBanner(dto.getImgBanner());
        pelicula.setDuracionMinutos(dto.getDuracionMinutos());
        pelicula.setUrlStream(dto.getUrlStream());
        if (dto.getFormatoStream() != null) {
            pelicula.setFormatoStream(dto.getFormatoStream());
        }

        List<Genero> nuevosGeneros = generoRepository.findAllById(dto.getGeneroIds());
        pelicula.setGeneros(new HashSet<>(nuevosGeneros));
        Pelicula actualizada = peliculaRepository.save(pelicula);

        return mapearAResumenDto(actualizada);
    }

    @Override
    public void cambiarEstado(Long id) {
        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Película no encontrada"));

        pelicula.setEstaActivo(!pelicula.getEstaActivo());

        peliculaRepository.save(pelicula);
    }

    @Override
    public List<PeliculaResumenAdminDto> listarTodoAdmin() {
        List<Pelicula> peliculas = peliculaRepository.findAll();
        return peliculas.stream()
                .map(this::mapearAResumenDto)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        if (!peliculaRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. ID no encontrado.");
        }
        peliculaRepository.deleteById(id);
    }

    @Override
    public List<PeliculaCardDto> listarParaHome() {
        return peliculaRepository.findByEstaActivoTrue().stream()
                .map(p -> PeliculaCardDto.builder()
                        .id(p.getId())
                        .titulo(p.getTitulo())
                        .imgPoster(p.getImgPoster())
                        .slug(p.getSlug())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public PeliculaDetalleDto obtenerDetallePorSlug(String slug) {
        Pelicula p = peliculaRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Película no encontrada (404)"));

        if (!p.getEstaActivo()) {
            throw new RuntimeException("Este contenido ya no está disponible.");
        }
        List<String> nombresGeneros = p.getGeneros().stream()
                .map(Genero::getNombre)
                .collect(Collectors.toList());

        return PeliculaDetalleDto.builder()
                .id(p.getId())
                .titulo(p.getTitulo())
                .slug(p.getSlug())
                .descripcion(p.getDescripcion())
                .anioLanzamiento(p.getAnioLanzamiento())
                .imgPoster(p.getImgPoster())
                .imgBanner(p.getImgBanner())
                .duracionMinutos(p.getDuracionMinutos())
                .generosNombres(nombresGeneros)
                .build();
    }

    @Override
    public PeliculaPlayerDto obtenerVideoPorSlug(String slug) {
        Pelicula p = peliculaRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Película no encontrada"));

        return PeliculaPlayerDto.builder()
                .id(p.getId())
                .titulo(p.getTitulo())
                .slug(p.getSlug())
                .urlStream(p.getUrlStream())
                .formatoStream(p.getFormatoStream())
                .imgPoster(p.getImgPoster())
                .build();
    }

    private PeliculaResumenAdminDto mapearAResumenDto(Pelicula p) {
        List<String> generos = p.getGeneros().stream()
                .map(Genero::getNombre)
                .collect(Collectors.toList());

        return PeliculaResumenAdminDto.builder()
                .id(p.getId())
                .titulo(p.getTitulo())
                .imgPoster(p.getImgPoster())
                .estaActivo(p.getEstaActivo())
                .duracionMinutos(p.getDuracionMinutos())
                .generosNombres(generos)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PeliculaGuardarDto obtenerParaEditar(Long id) {
        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Película no encontrada"));

        // Extraer solo los IDs de los géneros para el formulario
        Set<Integer> generoIds = pelicula.getGeneros().stream()
                .map(Genero::getId)
                .collect(Collectors.toSet());

        return PeliculaGuardarDto.builder()
                .titulo(pelicula.getTitulo())
                .descripcion(pelicula.getDescripcion())
                .anioLanzamiento(pelicula.getAnioLanzamiento())
                .imgPoster(pelicula.getImgPoster())
                .imgBanner(pelicula.getImgBanner())
                .duracionMinutos(pelicula.getDuracionMinutos())
                .urlStream(pelicula.getUrlStream())
                .formatoStream(pelicula.getFormatoStream())
                .generoIds(generoIds) // <--- Aquí pasamos los IDs recuperados
                .build();
    }
}