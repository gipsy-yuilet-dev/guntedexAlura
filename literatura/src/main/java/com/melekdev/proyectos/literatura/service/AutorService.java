package com.melekdev.proyectos.literatura.service;

import com.melekdev.proyectos.literatura.model.Autor;
import com.melekdev.proyectos.literatura.repository.AutorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AutorService {

    private final AutorRepository autorRepository;

    @Autowired
    public AutorService(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    public Optional<Autor> obtenerAutorPorNombre(String nombre){
        return autorRepository.obtenerAutorPorNombre(nombre);
    }

    public void guardarAutor(Autor autor) {
        autorRepository.save(autor);
    }

    public List<Autor> obtenerTodosLosAutores(){
        return autorRepository.findAll();
    }

    public List<Autor> obtenerAutoresVivosEnAnio(int anio){
        return autorRepository.obtenerAutoresVivosEnAnio(anio);
    }

    public Optional<Autor> buscarPorId(Long id) {
        return autorRepository.findById(id);
    }

    public void eliminarAutorPorId(Long id) {
        autorRepository.deleteById(id);
    }

    public void actualizarAutor(Autor autor) {
        autorRepository.save(autor);
    }
}
