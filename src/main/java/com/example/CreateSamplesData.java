package com.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.entities.Presentacion;
import com.example.entities.Producto;
import com.example.services.PresentacionService;
import com.example.services.ProductoService;
import com.example.spring_security.jwt.models.ERole;
import com.example.spring_security.jwt.models.Role;
import com.example.spring_security_jwt.repository.RoleRepository;

@Configuration
public class CreateSamplesData {

        @Bean
        public CommandLineRunner samplesData(ProductoService productoService,
                        PresentacionService presentacionService, RoleRepository roleRepository) {

                return args -> {

                        // Crear presentaciones para los productos

                        presentacionService.save(
                                        Presentacion.builder()
                                                        .name("unidad")
                                                        .build());

                        presentacionService.save(
                                        Presentacion.builder()
                                                        .name("decena")
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("rezma de papel")
                                                        .description("Description")
                                                        .price(3.75)
                                                        .stock(10)
                                                        .presentacion(presentacionService.findById(1))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("cartas")
                                                        .description("Description")
                                                        .price(1)
                                                        .stock(10)
                                                        .presentacion(presentacionService.findById(2))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("guitarra de juguete")
                                                        .description("Description")
                                                        .price(4.5)
                                                        .stock(5)
                                                        .presentacion(presentacionService.findById(1))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("teclado para computadora")
                                                        .description("Description")
                                                        .price(15)
                                                        .stock(5)
                                                        .presentacion(presentacionService.findById(1))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("teclado para laptop")
                                                        .description("Description")
                                                        .price(40)
                                                        .stock(5)
                                                        .presentacion(presentacionService.findById(1))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("bocinas bluetooth")
                                                        .description("Description")
                                                        .price(15)
                                                        .stock(5)
                                                        .presentacion(presentacionService.findById(1))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("lapices 2b")
                                                        .description("Description")
                                                        .price(1.50)
                                                        .stock(4)
                                                        .presentacion(presentacionService.findById(2))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("plumas color azul")
                                                        .description("Description")
                                                        .price(2)
                                                        .stock(10)
                                                        .presentacion(presentacionService.findById(2))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("monitor del 15p")
                                                        .description("Description")
                                                        .price(40)
                                                        .stock(5)
                                                        .presentacion(presentacionService.findById(1))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("cargador samsung")
                                                        .description("Description")
                                                        .price(10)
                                                        .stock(10)
                                                        .presentacion(presentacionService.findById(1))
                                                        .build());

                        productoService.save(
                                        Producto.builder()
                                                        .name("mouse básico")
                                                        .description("Description")
                                                        .price(5)
                                                        .stock(5)
                                                        .presentacion(presentacionService.findById(1))
                                                        .build());

                        // Agregamos los roles de USER y ADMIN
                        roleRepository.save(Role.builder().name(ERole.ROLE_ADMIN).build());
                        roleRepository.save(Role.builder().name(ERole.ROLE_USER).build());
                };

        }

}
