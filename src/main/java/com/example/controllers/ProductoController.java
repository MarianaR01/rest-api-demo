package com.example.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.entities.Producto;
import com.example.services.ProductoService;

import lombok.RequiredArgsConstructor;

/**
 * La anotacion @RestController es para que todos los metodos que van a ser creados dentro de este controlador y reciben peticiones a través del protocolo HTTP, mediante los verbos correspondientes (GET, POST, PUT, DELETE, PATCH, ect.) devuelvan o reciban datos en formato de JSON (JavaScript Object Notation)
 */
@RestController

/**
 * Una API REST esta orientada al recurso, es decir, que el controlador necesita que se le especifique que recurso va a responder, por ejemplo en esto seria /productos, y en dependencia del verbo del protocolo HTTP se estaria haciendo una peticion (request) contreta. Por ejemplo: Si el verbo es GET, significa que estamos solicitando todos los productos al recurso /productos. Si el verbo es POST significa que queremos recibir un producto en formato JSON, en el cuerpo de la peticion (request) y persistirlo (guardarlo) en las tablas correspondientes.
 */
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    // Metodo que devuelve un listado de todos los productos, con su presentacion, en formato JSON

    /* 
     * IMPORTANTE!!!
     * 
     * Una API REST tiene que devolver informacion respecto a como ha sido solucionada la peticion (request), por ejemplo: el codigo 200 significa estado OK de la peticion, el codigo 201 significa CREATED, el codigo 500 significaria que el servidor no ha podido cumplimentar la peticion, el codigo 401 NO ENCONTRADO, el codigo 403 PROHIBIDO, etc. Todos estos codigos se pueden encontrar en el sitio de W3Schools
     * 
     * https://www.w3schools.com/tags/ref_httpmessages.asp
     * 
     */

    /* 
     * El metodo siguiente va a responder a una peticion (request) del tipo:
     * 
     * http://localhost:8080/productos?page=0&size=3
     * 
     * Donde los parametros page y size seran utilizados para la paginacion, y no seran requeridos, es decir, que no son obligatorios que se suministren. Y en caso de NO ser suministrados (page y size), los productos se van a devolver ordenados.
     */

    @GetMapping
    public ResponseEntity<List<Producto>> findAll(
        @RequestParam(name = "page", required = false) Integer page,
        @RequestParam(name = "size", required = false) Integer size) {

            Sort sort = Sort.by("name");
            List<Producto> productos;

        // Comprobar si en la peticion vienen los parametros page y size lo cual indicaria que tenemos que devolver el listado de productos paginados

        if (page != null && size != null) {

            Pageable pageable = PageRequest.of(page, size, sort);

            Page<Producto> pageProductos = productoService.findAll(pageable);

            // El listado de los productos hay que extraerlo del Page de Producto

            productos = pageProductos.getContent();
            
        } else {

            // Devolver los productos ordenados, sin paginacion

            productos = productoService.findAll(sort);
        }

        return new ResponseEntity<List<Producto>>(productos, HttpStatus.OK);
    }



}
