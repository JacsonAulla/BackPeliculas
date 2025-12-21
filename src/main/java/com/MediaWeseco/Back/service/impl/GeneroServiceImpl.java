package com.MediaWeseco.Back.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.MediaWeseco.Back.dtos.generos.GeneroDto;
import com.MediaWeseco.Back.models.Genero;
import com.MediaWeseco.Back.repository.GeneroRepository;
import com.MediaWeseco.Back.service.GeneroService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GeneroServiceImpl implements GeneroService {

    private final GeneroRepository generoRepository;

    @Override
    public List<GeneroDto> listarGeneros() {
        return generoRepository.findAll().stream()
                .map(this::mapearADto)
                .collect(Collectors.toList());
    }

    @Override
    public GeneroDto guardarGenero(GeneroDto dto) {
        if (generoRepository.existsByNombre(dto.getNombre())) {
            throw new RuntimeException("El género '" + dto.getNombre() + "' ya existe.");
        }

        Genero genero = new Genero();
        genero.setNombre(dto.getNombre());

        Genero guardado = generoRepository.save(genero);

        return mapearADto(guardado);
    }

    @Override
    public GeneroDto actualizarGenero(Integer id, GeneroDto dto) {
        Genero genero = generoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Género no encontrado con ID: " + id));

        if (!genero.getNombre().equals(dto.getNombre()) &&
                generoRepository.existsByNombre(dto.getNombre())) {
            throw new RuntimeException("El nombre '" + dto.getNombre() + "' ya está usado por otro género.");
        }

        genero.setNombre(dto.getNombre());
        Genero actualizado = generoRepository.save(genero);

        return mapearADto(actualizado);
    }

    @Override
    public void eliminarGenero(Integer id) {
        if (!generoRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Género no encontrado.");
        }
        generoRepository.deleteById(id);
    }

    private GeneroDto mapearADto(Genero genero) {
        return GeneroDto.builder()
                .id(genero.getId())
                .nombre(genero.getNombre())
                .build();
    }
}