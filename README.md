# 📚 LiterAlura - Catálogo de Libros

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)

## 📖 Descripción
LiterAlura es una aplicación de consola desarrollada en Java con Spring Boot que permite a los usuarios buscar libros, consultar información sobre autores y filtrar resultados mediante una base de datos local. El sistema consume la API pública de **Gutendex** para obtener datos reales de la biblioteca Project Gutenberg.

Este proyecto fue desarrollado como parte del desafío Back End de **Alura Latam (Oracle Next Education)**.

## 🚀 Funcionalidades
El sistema cuenta con un menú interactivo con las siguientes opciones:

1.  **Buscar libro por título:** Consulta la API, guarda el libro y el autor en la base de datos (evitando duplicados).
2.  **Listar libros registrados:** Muestra todos los libros guardados localmente.
3.  **Listar autores registrados:** Muestra los autores almacenados.
4.  **Listar autores vivos en un año:** Filtra autores según su fecha de nacimiento y fallecimiento.
5.  **Listar libros por idioma:** Filtra libros por idioma (ES, EN, FR, PT).
6.  **Top 10:** Muestra los 10 libros más descargados de la base de datos.
7.  **Buscar Autor:** Búsqueda de autores en la base de datos por nombre.
8.  **Estadísticas:** Genera reportes sobre el número de descargas (media, máx, mín).

## 🛠️ Tecnologías Utilizadas
* **Java 17**: Lenguaje de programación.
* **Spring Boot**: Framework para facilitar la configuración y despliegue.
* **Spring Data JPA**: Para la persistencia de datos y mapeo Objeto-Relacional (ORM).
* **PostgreSQL**: Base de datos relacional.
* **Jackson**: Para la deserialización de datos JSON provenientes de la API.
* **Maven**: Gestión de dependencias.

## ⚙️ Configuración y Ejecución

### Prerrequisitos
* Tener instalado Java 17 o superior.
* Tener PostgreSQL instalado y corriendo (Puerto 5432).
* Maven.

### Pasos
1.  Clonar el repositorio.
2.  Crear una base de datos en PostgreSQL llamada `literalura`.
3.  Configurar las variables de entorno en `src/main/resources/application.properties`:
    ```properties
    spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
    spring.datasource.username=tu_usuario
    spring.datasource.password=tu_contraseña
    ```
4.  Ejecutar el proyecto desde su IDE favorito o por consola:
    ```bash
    mvn spring-boot:run
    ```

## ✒️ Autor
Desarrollado por Juan Sebastian Baracaldo Carrillo.
