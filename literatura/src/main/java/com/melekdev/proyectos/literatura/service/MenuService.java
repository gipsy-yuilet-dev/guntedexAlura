package com.melekdev.proyectos.literatura.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.melekdev.proyectos.literatura.api.PeticionDeApi;
import com.melekdev.proyectos.literatura.model.Idioma;
import com.melekdev.proyectos.literatura.model.Libro;
import com.melekdev.proyectos.literatura.model.LibroRecord;
import com.melekdev.proyectos.literatura.model.Autor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MenuService {
    private final PeticionDeApi peticionDeApi;
    private final Scanner sc;
    private final LibroService libroService;
    private final AutorService autorService;
    private final ObjectMapper objectMapper;

    @Autowired
    public MenuService(LibroService libroService, AutorService autorService, PeticionDeApi peticionDeApi, ObjectMapper objectMapper) {
        this.peticionDeApi = peticionDeApi;
        this.sc = new Scanner(System.in);
        this.libroService = libroService;
        this.autorService = autorService;
        this.objectMapper = objectMapper;
    }

    public void guardarLibro() {
        List<LibroRecord> librosObtenidos = obtenerLibrosApi();

        if (librosObtenidos.isEmpty()) {
            System.out.println("No se encontró ningun libro");
            return;
        }

        System.out.println("Escoja un libro para guardar[0-Cancelar]");
        for (int i = 0; i < librosObtenidos.size(); i++) {
            String titulo = librosObtenidos.get(i).titulo();
            String idioma = librosObtenidos.get(i).idiomas().isEmpty() ? "Desconocido" : librosObtenidos.get(i).idiomas().get(0);
            String autor = librosObtenidos.get(i).autores().isEmpty() ? "Desconocido" : librosObtenidos.get(i).autores().get(0).nombre();
            System.out.println((i + 1) + " - " + titulo + " - " + idioma + " - " + autor);
        }

        int opcion = leerEntero("Ingrese una opción: ");
        if (opcion == 0) {
            return;
        }
        if (opcion < 1 || opcion > librosObtenidos.size()) {
            System.out.println("Error: número erroneo");
            return;
        }

        LibroRecord libroRecord = librosObtenidos.get(opcion - 1);
        Optional<Libro> libroTraidoDelRepo = libroService.obtenerLibroPorNombre(libroRecord.titulo());
        String nombreAutor = libroRecord.autores().isEmpty() ? "" : libroRecord.autores().get(0).nombre();
        Optional<Autor> autorTraidodelRepo = autorService.obtenerAutorPorNombre(nombreAutor);

        if (libroTraidoDelRepo.isPresent()) {
            System.out.println("Error: no se puede registrar dos veces el mismo libro");
            return;
        }

        Libro libro = new Libro(libroRecord);

        if (!autorTraidodelRepo.isPresent() && !nombreAutor.isEmpty()) {
            Autor autorNuevo = libro.getAutor();
            autorService.guardarAutor(autorNuevo);
        }

        libroService.guardarLibro(libro);
    }

    public List<LibroRecord> obtenerLibrosApi() {
        System.out.print("Ingrese el título del libro [0-Cancelar]: ");
        String titulo = sc.nextLine();
        if (titulo.equals("0")) {
            return Collections.emptyList();
        }
        String json = peticionDeApi.obtenerDatos(titulo);
        try {
            return Arrays.asList(objectMapper.readValue(json, LibroRecord[].class));
        } catch (Exception e) {
            System.out.println("Error al parsear los libros");
            return Collections.emptyList();
        }
    }

    public void listarLibrosRegistrados() {
        List<Libro> libros = libroService.obtenerTodosLosLibros();
        libros.forEach(Libro::imprimirInformacion);
    }

    public void listarAutoresRegistrados() {
        List<Autor> autores = autorService.obtenerTodosLosAutores();
        autores.forEach(Autor::imprimirInformacion);
    }

    public void listarAutoresVivosEnAnio() {
        int anio = leerEntero("Ingrese año: ");
        if (anio < 0) {
            System.out.println("Error: debe ingresar un número válido");
            return;
        }
        List<Autor> autores = autorService.obtenerAutoresVivosEnAnio(anio);
        autores.forEach(Autor::imprimirInformacion);
    }

    public void listarLibrosPorIdioma() {
        Idioma.listarIdiomas();
        System.out.print("Ingrese el codigo del idioma [0-Cancelar]: ");
        String idiomaBuscado = sc.nextLine();
        if (idiomaBuscado.equals("0")) {
            return;
        }
        List<Libro> libros = libroService.obtenerLibrosPorIdioma(Idioma.stringToEnum(idiomaBuscado));
        libros.forEach(Libro::imprimirInformacion);
    }

    public void agregarLibro() {
        // Pide datos por consola y llama a libroService.guardarLibro(...)
    }

    public void agregarAutor() {
        // Pide datos por consola y llama a autorService.guardarAutor(...)
    }

    public void actualizarLibro() {
        System.out.print("ID del libro a actualizar: ");
        Long id = Long.parseLong(sc.nextLine());
        Optional<Libro> libroOpt = libroService.buscarPorId(id);
        if (libroOpt.isEmpty()) {
            System.out.println("Libro no encontrado.");
            return;
        }
        Libro libro = libroOpt.get();
        System.out.print("Nuevo título (" + libro.getTitulo() + "): ");
        String titulo = sc.nextLine();
        if (!titulo.isBlank()) libro.setTitulo(titulo);
        System.out.print("Nuevo idioma (" + libro.getIdioma() + "): ");
        String idioma = sc.nextLine();
        if (!idioma.isBlank()) libro.setIdioma(Idioma.valueOf(idioma.toUpperCase()));
        System.out.print("Nuevo número de descargas (" + libro.getNumeroDeDescargas() + "): ");
        String descargas = sc.nextLine();
        if (!descargas.isBlank()) libro.setNumeroDeDescargas(Integer.parseInt(descargas));
        libroService.actualizarLibro(libro);
        System.out.println("Libro actualizado correctamente.");
    }

    public void eliminarLibro() {
        System.out.print("ID del libro a eliminar: ");
        Long id = Long.parseLong(sc.nextLine());
        libroService.eliminarLibroPorId(id);
        System.out.println("Libro eliminado correctamente.");
    }

    public void buscarLibroPorTitulo() {
        System.out.print("Ingrese el título del libro: ");
        String titulo = sc.nextLine();
        Optional<Libro> libro = libroService.obtenerLibroPorNombre(titulo);
        if (libro.isPresent()) {
            libro.get().imprimirInformacion();
        } else {
            System.out.println("No se encontró el libro con ese título.");
        }
    }

    public void agregarLibroManual() {
        System.out.print("Título: ");
        String titulo = sc.nextLine();
        System.out.print("Idioma: ");
        String idiomaStr = sc.nextLine();
        System.out.print("Número de descargas: ");
        int descargas = Integer.parseInt(sc.nextLine());
        System.out.print("ID del autor: ");
        Long autorId = Long.parseLong(sc.nextLine());
        Optional<Autor> autorOpt = autorService.buscarPorId(autorId);
        if (autorOpt.isEmpty()) {
            System.out.println("Autor no encontrado.");
            return;
        }
        Libro libro = new Libro();
        libro.setTitulo(titulo);
        libro.setIdioma(Idioma.valueOf(idiomaStr.toUpperCase()));
        libro.setNumeroDeDescargas(descargas);
        libro.setAutor(autorOpt.get());
        libroService.guardarLibro(libro);
        System.out.println("Libro guardado correctamente.");
    }

    public void agregarAutorManual() {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Año de nacimiento: ");
        Integer nacimiento = Integer.parseInt(sc.nextLine());
        System.out.print("Año de fallecimiento (o 0 si vive): ");
        Integer fallecimiento = Integer.parseInt(sc.nextLine());
        if (fallecimiento == 0) fallecimiento = null;
        Autor autor = new Autor();
        autor.setNombre(nombre);
        autor.setFechaNacimiento(nacimiento);
        autor.setFechaFallecimiento(fallecimiento);
        autorService.guardarAutor(autor);
        System.out.println("Autor guardado correctamente.");
    }

    public void actualizarAutor() {
        System.out.print("ID del autor a actualizar: ");
        Long id = Long.parseLong(sc.nextLine());
        Optional<Autor> autorOpt = autorService.buscarPorId(id);
        if (autorOpt.isEmpty()) {
            System.out.println("Autor no encontrado.");
            return;
        }
        Autor autor = autorOpt.get();
        System.out.print("Nuevo nombre (" + autor.getNombre() + "): ");
        String nombre = sc.nextLine();
        if (!nombre.isBlank()) autor.setNombre(nombre);
        System.out.print("Nuevo año de nacimiento (" + autor.getFechaNacimiento() + "): ");
        String nacimiento = sc.nextLine();
        if (!nacimiento.isBlank()) autor.setFechaNacimiento(Integer.parseInt(nacimiento));
        System.out.print("Nuevo año de fallecimiento (" + autor.getFechaFallecimiento() + "): ");
        String fallecimiento = sc.nextLine();
        if (!fallecimiento.isBlank()) autor.setFechaFallecimiento(Integer.parseInt(fallecimiento));
        autorService.actualizarAutor(autor);
        System.out.println("Autor actualizado correctamente.");
    }

    public void eliminarAutor() {
        System.out.print("ID del autor a eliminar: ");
        Long id = Long.parseLong(sc.nextLine());
        autorService.eliminarAutorPorId(id);
        System.out.println("Autor eliminado correctamente.");
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = sc.nextLine();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: debe ingresar un número");
            }
        }
    }
}

