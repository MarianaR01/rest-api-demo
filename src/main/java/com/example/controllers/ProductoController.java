package com.example.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.entities.Producto;
import com.example.services.ProductoService;

import lombok.RequiredArgsConstructor;

/**
 * La anotacion @RestController es para que todos los metodos que van a ser creados dentro de este 
 * controlador y reciben peticiones a través del protocolo HTTP, mediante los verbos correspondientes 
 * (GET, POST, PUT, DELETE, PATCH, ect.) devuelvan o reciban datos en formato de JSON (JavaScript Object Notation)
 */
@RestController

/**
 * Una API REST esta orientada al recurso, es decir, que el controlador necesita que se le especifique
 * que recurso va a responder, por ejemplo en esto seria /productos, y en dependencia del verbo del protocolo
 * HTTP se estaria haciendo una peticion (request) contreta. Por ejemplo: Si el verbo es GET, significa
 * que estamos solicitando todos los productos al recurso /productos. Si el verbo es POST significa que queremos
 * recibir un producto en formato JSON, en el cuerpo de la peticion (request) y persistirlo (guardarlo)
 * en las tablas correspondientes
 */
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    // Metodo que devuelve un listado de todos los productos, con su presentacion, en formato JSON
    @GetMapping
    public List<Producto> findAll() {
        return productoService.findAll();
    }



}
