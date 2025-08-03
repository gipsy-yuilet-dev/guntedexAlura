package com.melekdev.proyectos.literatura.service;

import com.melekdev.proyectos.literatura.model.Libro;
import com.melekdev.proyectos.literatura.model.Idioma;
import com.melekdev.proyectos.literatura.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    @Autowired
    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public Optional<Libro> obtenerLibroPorNombre(String nombre) {
        return libroRepository.obtenerLibroPorNombre(nombre);
    }

    public List<Libro> obtenerTodosLosLibros() {
        return libroRepository.findAll();
    }

    public List<Libro> obtenerLibrosPorIdioma(Idioma idioma) {
        return libroRepository.obtenerLibrosPorIdioma(idioma);
    }

    public void guardarLibro(Libro libro) {
        libroRepository.save(libro);
    }

    public Optional<Libro> buscarPorId(Long id) {
        return libroRepository.findById(id);
    }

    public void eliminarLibroPorId(Long id) {
        libroRepository.deleteById(id);
    }

    public void actualizarLibro(Libro libro) {
        libroRepository.save(libro);
    }
}

