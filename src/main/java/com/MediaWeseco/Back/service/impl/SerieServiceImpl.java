package com.MediaWeseco.Back.service.impl;

import com.MediaWeseco.Back.dtos.series.SerieCardDto;
import com.MediaWeseco.Back.dtos.series.SerieDetalleDto;
import com.MediaWeseco.Back.dtos.series.SerieGuardarDto;
import com.MediaWeseco.Back.dtos.series.SerieResumenAdminDto;
import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.EpisodioResumenDto;
import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.TemporadaDetalleDto;
import com.MediaWeseco.Back.models.Episodio;
import com.MediaWeseco.Back.models.Genero;
import com.MediaWeseco.Back.models.Serie;
import com.MediaWeseco.Back.models.Temporada;
import com.MediaWeseco.Back.models.TipoContenido;
import com.MediaWeseco.Back.repository.*; // Importamos todos los repos
import com.MediaWeseco.Back.service.SerieService;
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
public class SerieServiceImpl implements SerieService {

    private final SerieRepository serieRepository;
    private final ContenidoRepository contenidoRepository; // <--- NUEVO: Para validar slugs globales
    private final TipoContenidoRepository tipoContenidoRepository;
    private final GeneroRepository generoRepository;
    private final TemporadaRepository temporadaRepository;
    private final EpisodioRepository episodioRepository;

    @Override
    @Transactional
    public SerieResumenAdminDto guardar(SerieGuardarDto dto) {
        String slug = SlugUtils.toSlug(dto.getTitulo());

        // CAMBIO: Validamos en la tabla PADRE (Contenido) para evitar choques con
        // Películas
        if (contenidoRepository.existsBySlug(slug)) {
            throw new RuntimeException("Ya existe contenido (Película o Serie) con ese título.");
        }

        TipoContenido tipoSerie = tipoContenidoRepository.findByNombre("SERIE")
                .orElseThrow(() -> new RuntimeException("Error crítico: No existe el tipo 'SERIE'."));

        List<Genero> generos = generoRepository.findAllById(dto.getGeneroIds());
        if (generos.isEmpty())
            throw new RuntimeException("Debes asignar al menos un género.");

        Serie serie = new Serie();
        serie.setTitulo(dto.getTitulo());
        serie.setSlug(slug);
        serie.setDescripcion(dto.getDescripcion());
        serie.setAnioLanzamiento(dto.getAnioLanzamiento());
        serie.setImgPoster(dto.getImgPoster());
        serie.setImgBanner(dto.getImgBanner());
        serie.setEstaActivo(true);
        serie.setTipoContenido(tipoSerie);
        serie.setGeneros(new HashSet<>(generos));
        serie.setEstadoSerie(dto.getEstadoSerie() != null ? dto.getEstadoSerie() : "FINALIZADA");

        Serie guardada = serieRepository.save(serie);
        return mapearAResumenDto(guardada);
    }

    @Override
    @Transactional
    public SerieResumenAdminDto actualizar(Long id, SerieGuardarDto dto) {
        Serie serie = serieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Serie no encontrada"));

        if (!serie.getTitulo().equals(dto.getTitulo())) {
            String nuevoSlug = SlugUtils.toSlug(dto.getTitulo());
            // CAMBIO: Validamos en ContenidoRepository
            if (contenidoRepository.existsBySlug(nuevoSlug))
                throw new RuntimeException("El título ya existe en otra serie o película.");
            serie.setSlug(nuevoSlug);
        }

        serie.setTitulo(dto.getTitulo());
        serie.setDescripcion(dto.getDescripcion());
        serie.setAnioLanzamiento(dto.getAnioLanzamiento());
        serie.setImgPoster(dto.getImgPoster());
        serie.setImgBanner(dto.getImgBanner());
        serie.setEstadoSerie(dto.getEstadoSerie());

        List<Genero> generos = generoRepository.findAllById(dto.getGeneroIds());
        serie.setGeneros(new HashSet<>(generos));

        Serie actualizada = serieRepository.save(serie);
        return mapearAResumenDto(actualizada);
    }

    // --- NUEVO MÉTODO PARA EL FORMULARIO DE EDICIÓN ---
    @Override
    @Transactional(readOnly = true)
    public SerieGuardarDto obtenerParaEditar(Long id) {
        Serie serie = serieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Serie no encontrada"));

        Set<Integer> generoIds = serie.getGeneros().stream()
                .map(Genero::getId)
                .collect(Collectors.toSet());

        return SerieGuardarDto.builder()
                .titulo(serie.getTitulo())
                .descripcion(serie.getDescripcion())
                .anioLanzamiento(serie.getAnioLanzamiento())
                .imgPoster(serie.getImgPoster())
                .imgBanner(serie.getImgBanner())
                .estadoSerie(serie.getEstadoSerie())
                .generoIds(generoIds)
                .build();
    }
    // --------------------------------------------------

    @Override
    public void cambiarEstado(Long id) {
        Serie serie = serieRepository.findById(id).orElseThrow(() -> new RuntimeException("Serie no encontrada"));
        serie.setEstaActivo(!serie.getEstaActivo());
        serieRepository.save(serie);
    }

    @Override
    public List<SerieResumenAdminDto> listarTodoAdmin() {
        return serieRepository.findAll().stream()
                .map(this::mapearAResumenDto)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        if (!serieRepository.existsById(id))
            throw new RuntimeException("Serie no encontrada");
        serieRepository.deleteById(id);
    }

    @Override
    public List<SerieCardDto> listarParaHome() {
        return serieRepository.findByEstaActivoTrue().stream()
                .map(s -> SerieCardDto.builder()
                        .id(s.getId())
                        .titulo(s.getTitulo())
                        .imgPoster(s.getImgPoster())
                        .slug(s.getSlug())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SerieDetalleDto obtenerDetallePorSlug(String slug) {
        Serie s = serieRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Serie no encontrada"));

        if (!s.getEstaActivo())
            throw new RuntimeException("No disponible.");

        List<String> generos = s.getGeneros().stream().map(Genero::getNombre).collect(Collectors.toList());
        List<Temporada> temporadasEntidad = temporadaRepository.findBySerieIdOrderByNumeroTemporadaAsc(s.getId());

        List<TemporadaDetalleDto> temporadasDto = temporadasEntidad.stream().map(t -> {
            List<Episodio> episodiosEntidad = episodioRepository.findByTemporadaIdOrderByNumeroEpisodioAsc(t.getId());
            List<EpisodioResumenDto> episodiosDto = episodiosEntidad.stream().map(e -> EpisodioResumenDto.builder()
                    .id(e.getId())
                    .numeroEpisodio(e.getNumeroEpisodio())
                    .titulo(e.getTitulo())
                    .descripcion(e.getDescripcion())
                    .duracionMinutos(e.getDuracionMinutos())
                    .imgMiniatura(e.getImgMiniatura())
                    .build()).collect(Collectors.toList());

            return TemporadaDetalleDto.builder()
                    .id(t.getId())
                    .numeroTemporada(t.getNumeroTemporada())
                    .titulo(t.getTitulo())
                    .episodios(episodiosDto)
                    .build();
        }).collect(Collectors.toList());

        return SerieDetalleDto.builder()
                .id(s.getId())
                .titulo(s.getTitulo())
                .slug(s.getSlug())
                .descripcion(s.getDescripcion())
                .anioLanzamiento(s.getAnioLanzamiento())
                .imgPoster(s.getImgPoster())
                .imgBanner(s.getImgBanner())
                .estadoSerie(s.getEstadoSerie())
                .generosNombres(generos)
                .temporadas(temporadasDto)
                .build();
    }

    private SerieResumenAdminDto mapearAResumenDto(Serie s) {
        List<String> generos = s.getGeneros().stream().map(Genero::getNombre).collect(Collectors.toList());
        int totalTemporadas = (s.getTemporadas() != null) ? s.getTemporadas().size() : 0;

        return SerieResumenAdminDto.builder()
                .id(s.getId())
                .titulo(s.getTitulo())
                .imgPoster(s.getImgPoster())
                .estaActivo(s.getEstaActivo())
                .estadoSerie(s.getEstadoSerie())
                .totalTemporadas(totalTemporadas)
                .generosNombres(generos)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public SerieDetalleDto obtenerContenidoPorId(Long id) {
        // 1. Buscamos la serie por ID
        Serie s = serieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Serie no encontrada"));

        // 2. Mapeamos géneros
        List<String> generos = s.getGeneros().stream()
                .map(Genero::getNombre)
                .collect(Collectors.toList());

        // 3. Buscamos Temporadas y sus Episodios (Lógica manual para garantizar orden)
        List<Temporada> temporadasEntidad = temporadaRepository.findBySerieIdOrderByNumeroTemporadaAsc(s.getId());

        List<TemporadaDetalleDto> temporadasDto = temporadasEntidad.stream().map(t -> {

            // Buscar episodios de esta temporada
            List<Episodio> episodiosEntidad = episodioRepository.findByTemporadaIdOrderByNumeroEpisodioAsc(t.getId());

            // Convertir episodios a DTO
            List<EpisodioResumenDto> episodiosDto = episodiosEntidad.stream().map(e -> EpisodioResumenDto.builder()
                    .id(e.getId())
                    .numeroEpisodio(e.getNumeroEpisodio())
                    .titulo(e.getTitulo())
                    .descripcion(e.getDescripcion())
                    .duracionMinutos(e.getDuracionMinutos())
                    .imgMiniatura(e.getImgMiniatura())
                    .build()).collect(Collectors.toList());

            // Convertir Temporada a DTO
            return TemporadaDetalleDto.builder()
                    .id(t.getId())
                    .numeroTemporada(t.getNumeroTemporada())
                    .titulo(t.getTitulo())
                    .episodios(episodiosDto)
                    .build();
        }).collect(Collectors.toList());

        // 4. Retornamos el DTO Completo
        return SerieDetalleDto.builder()
                .id(s.getId())
                .titulo(s.getTitulo())
                .slug(s.getSlug())
                .descripcion(s.getDescripcion())
                .anioLanzamiento(s.getAnioLanzamiento())
                .imgPoster(s.getImgPoster())
                .imgBanner(s.getImgBanner())
                .estadoSerie(s.getEstadoSerie())
                .generosNombres(generos)
                .temporadas(temporadasDto) // <--- Aquí va el árbol completo
                .build();
    }
}