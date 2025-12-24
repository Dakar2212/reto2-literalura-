package com.alura.literalura.principal;

import com.alura.literalura.model.*;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.service.ConsumoApi;
import com.alura.literalura.service.ConvierteDatos;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoApi consumoApi = new ConsumoApi();
    private ConvierteDatos conversor = new ConvierteDatos();
    private final String URL_BASE = "https://gutendex.com/books/";

    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    
                    ---------------------------------------
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    
                    --- EXTRAS ---
                    6 - Top 10 libros más descargados
                    7 - Buscar autor por nombre
                    8 - Estadísticas generales
                    
                    0 - Salir
                    ---------------------------------------
                    Elija una opción:
                    """;
            System.out.println(menu);
            try {
                opcion = teclado.nextInt();
                teclado.nextLine();
            } catch (Exception e) {
                System.out.println("Opción inválida.");
                teclado.nextLine();
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroWeb();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivos();
                case 5 -> listarLibrosPorIdioma();
                case 6 -> top10Libros();
                case 7 -> buscarAutorPorNombre();
                case 8 -> generarEstadisticas();

                case 0 -> System.out.println("Cerrando la aplicación...");
                default -> System.out.println("Opción inválida");
            }
        }
    }

    private void buscarLibroWeb() {
        System.out.println("Ingrese el título del libro que desea buscar:");
        var tituloLibro = teclado.nextLine();
        var json = consumoApi.obtenerDatos(URL_BASE + "?search=" + tituloLibro.replace(" ", "+"));
        var datosBusqueda = conversor.obtenerDatos(json, DatosResultados.class);

        Optional<DatosLibro> libroBuscado = datosBusqueda.libros().stream()
                .findFirst();

        if (libroBuscado.isPresent()) {
            DatosLibro datos = libroBuscado.get();

            if (datos.autores().isEmpty()) {
                System.out.println("El libro no tiene autor registrado en la API.");
                return;
            }

            DatosAutor datosAutor = datos.autores().get(0);
            Autor autor;

            Optional<Autor> autorExistente = autorRepository.findByNombreContainsIgnoreCase(datosAutor.nombre());
            if (autorExistente.isPresent()) {
                autor = autorExistente.get();
            } else {
                autor = new Autor(datosAutor);
                autorRepository.save(autor);
            }

            try {
                Libro libro = new Libro(datos, autor);
                libroRepository.save(libro);
                System.out.println(libro);
                System.out.println("¡Libro guardado exitosamente!");
            } catch (Exception e) {
                System.out.println("El libro ya está registrado en la base de datos.");
            }
        } else {
            System.out.println("Libro no encontrado en la API.");
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
        } else {
            libros.forEach(System.out::println);
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
        } else {
            autores.forEach(System.out::println);
        }
    }

    private void listarAutoresVivos() {
        System.out.println("Ingrese el año vivo de autor(es) que desea buscar:");
        try {
            var anio = teclado.nextInt();
            List<Autor> autores = autorRepository.autoresVivosEnDeterminadoAnio(anio);
            if(autores.isEmpty()){
                System.out.println("No se encontraron autores vivos en el año " + anio);
            } else {
                autores.forEach(System.out::println);
            }
        } catch (Exception e) {
            System.out.println("Entrada inválida.");
            teclado.nextLine();
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("""
                Ingrese el idioma para buscar los libros:
                es - Español
                en - Inglés
                fr - Francés
                pt - Portugués
                """);
        var idioma = teclado.nextLine();
        List<Libro> libros = libroRepository.findByIdioma(idioma);
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en ese idioma.");
        } else {
            libros.forEach(System.out::println);
        }
    }

    private void top10Libros() {
        System.out.println("--- TOP 10 LIBROS MÁS DESCARGADOS ---");
        List<Libro> libros = libroRepository.findTop10ByOrderByNumeroDeDescargasDesc();
        libros.forEach(System.out::println);
    }

    private void buscarAutorPorNombre() {
        System.out.println("Ingrese el nombre del autor que desea buscar:");
        var nombre = teclado.nextLine();
        Optional<Autor> autor = autorRepository.findByNombreContainsIgnoreCase(nombre);

        if (autor.isPresent()) {
            System.out.println("\nAutor encontrado:");
            System.out.println(autor.get());
        } else {
            System.out.println("El autor no está registrado en la base de datos.");
        }
    }

    private void generarEstadisticas() {
        var libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay suficientes datos para generar estadísticas.");
            return;
        }

        java.util.DoubleSummaryStatistics est = libros.stream()
                .filter(l -> l.getNumeroDeDescargas() > 0)
                .mapToDouble(Libro::getNumeroDeDescargas)
                .summaryStatistics();

        System.out.println("--- ESTADÍSTICAS DE DESCARGAS ---");
        System.out.println("Cantidad media de descargas: " + est.getAverage());
        System.out.println("Cantidad máxima de descargas: " + est.getMax());
        System.out.println("Cantidad mínima de descargas: " + est.getMin());
        System.out.println("Cantidad de registros evaluados: " + est.getCount());
    }
}