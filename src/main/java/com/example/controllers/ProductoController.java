package com.example.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.entities.Producto;
import com.example.model.FileUploadResponse;
import com.example.services.ProductoService;
import com.example.utilities.FileDownloadUtil;
import com.example.utilities.FileUploadUtil;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;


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
    private final FileUploadUtil fileUploadUtil;
    private final FileDownloadUtil fileDownloadUtil;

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
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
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

    /* 
     * El metodo que persiste (guarda) un producto que se recibe en formato JSON, y ademas valida que el producto este bien formado, es decir, que los campos del JSON estan en el formato esperado y tengan los valores correctos.
     */

     @PostMapping (consumes = "multipart/form-data")
     @Transactional
     @PreAuthorize("hasRole('ADMIN')")
     public ResponseEntity<Map<String, Object>> saveProducto(@Valid @RequestPart Producto producto, BindingResult results, @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {

        ResponseEntity<Map<String, Object>> responseEntity = null;

        Map<String, Object> responseAsMap = new HashMap<>();

        // Comprobar si el producto recibido en el cuerpo tiene errores

        if (results.hasErrors()) {

            // Recuperar todos los errores que tiene el producto

            List<ObjectError> objectErrors = results.getAllErrors();

            // Hay que recorrer la lista de ObjectError para recuperar los mensajes de error por defecto que le voy a mostrar al cliente que ha hecho la peticion, es decir, que ha enviado el producto mal formado.

            // Los mensajes de error tienen que ser almacenados en una lista donde cada elemento de la lista sea un String.

            List<String> mensajeError = new ArrayList<>();

            objectErrors.stream().forEach(objectError -> mensajeError.add(objectError.getDefaultMessage()));

            responseAsMap.put("errores", mensajeError);
            responseAsMap.put("producto", producto);

            responseEntity = new ResponseEntity<Map<String, Object>>(responseAsMap, HttpStatus.BAD_REQUEST);

            return responseEntity;
            
        }

        /* 
         * Si no hay errores vamos a persistir (guardar) el producto recibido y devolver informacion al respecto como se requiere para una API REST
         * 
         * Comprobando previamente si me han enviado la imagen del producto, es decir, el file en el cuerpo de la peticion.
         */

         if (!file.isEmpty()) {
            
            /* 
             * Para gestionar el archivo de imagen recibido, vamos a crear un componente en un paquete llamado com.example.utilities, y en dicho componente crearemos un metodo que se encargara de guardar el archivo en una carpeta especifica del servidor (Files_upload), y devolver un codigo de 8 caracteres alfanumericos (letras y numeros) generado automaticamente. 
             */

             String fileCode = fileUploadUtil.saveFile(file.getOriginalFilename(), file);

             // Asociar el nombre del archivo recibido con la propiedad imagenProducto de la entidad Producto

             producto.setImagenProducto(fileCode + "-" + file.getOriginalFilename());

             /* 
              * Hay que proporcionar informacion respecto a la imagen guardada, para lo cual, en un paquete, que podria ser model (com.example.model), vamos a crear un Record FileUploadResponse
              */

              FileUploadResponse fileUploadResponse = new FileUploadResponse(fileCode + "-" + file.getOriginalFilename(), "/productos/fileDownload/" + fileCode, file.getSize());

              responseAsMap.put("Informacion de la imagen", fileUploadResponse);

         }

         try {

            Producto productoGuardado = productoService.save(producto);
            String mensaje = "El producto ha sido creado exitosamente";
            responseAsMap.put("mensaje", mensaje);
            responseAsMap.put("producto", productoGuardado);
            responseEntity = new ResponseEntity<Map<String, Object>>(responseAsMap, HttpStatus.CREATED);

         } catch (DataAccessException e) {

            String errorMessage = "El producto no se ha podido crear y la causa mas probable es: " + e.getMostSpecificCause();
            responseAsMap.put("error", errorMessage);
            responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.INTERNAL_SERVER_ERROR);

         }

        return responseEntity;

     }

     /* 
      * Metodo que recupera un producto por su id.

      Responde a una peticion (request) del tipo:
      http://localhost:8080/productos/1 
      Donde el numero 1 del final seria el id del producto
      */
    
      @GetMapping("/{id}")   
      @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")   
      public ResponseEntity<Map<String, Object>> findProductById(@PathVariable Integer id){

        ResponseEntity<Map<String, Object>> responseEntity = null;
        var responseAsMap = new HashMap<String, Object>();

        try {

            Producto producto = productoService.findById(id);
            if (producto != null) {

                String successMessage = "Se ha encontrado el producto con id " + id;
                responseAsMap.put("mensaje", successMessage);
                responseAsMap.put("producto", producto);
                responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.OK);
                
            } else {

                String notFoundMessage = "El producto con id " + id + ", no ha sido encontrado";
                responseAsMap.put("mensaje", notFoundMessage);
                responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.NOT_FOUND);
            }
            
        } catch (DataAccessException e) {
            
            String errorMessage = "Error grave y la causa mas probable es: " + e.getMostSpecificCause().getMessage();

            responseAsMap.put("mensaje", errorMessage);
            responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return responseEntity;

      }

      /* 
       * Metodo que actualiza (update) un producto dado el id del mismo.
       * 
       * Es basicamente igual al metodo que persiste el producto.
       * Respondera a una peticion del tipo siguiente, por ejemplo:
       * 
       * http://localhost:8080/productos/3
       * 
       * Y no habra ambiguedad con el metodo de buscar un producto por el id, porque el verbo utilizado del protocolo HTTP sera diferente, PUT en este caso.
       * 
       */

       @PutMapping("/{id}")
       @Transactional
       @PreAuthorize("hasRole('ADMIN')") 
       public ResponseEntity<Map<String, Object>> updateProducto(@Valid @RequestBody Producto producto, BindingResult results, @PathVariable Integer id) {

        ResponseEntity<Map<String, Object>> responseEntity = null;

        Map<String, Object> responseAsMap = new HashMap<>();

        // Comprobar si el producto recibido en el cuerpo tiene errores

        if (results.hasErrors()) {

            // Recuperar todos los errores que tiene el producto

            List<ObjectError> objectErrors = results.getAllErrors();

            // Hay que recorrer la lista de ObjectError para recuperar los mensajes de error por defecto que le voy a mostrar al cliente que ha hecho la peticion, es decir, que ha enviado el producto mal formado.

            // Los mensajes de error tienen que ser almacenados en una lista donde cada elemento de la lista sea un String.

            List<String> mensajeError = new ArrayList<>();

            objectErrors.stream().forEach(objectError -> mensajeError.add(objectError.getDefaultMessage()));

            responseAsMap.put("errores", mensajeError);
            responseAsMap.put("producto", producto);

            responseEntity = new ResponseEntity<Map<String, Object>>(responseAsMap, HttpStatus.BAD_REQUEST);

            return responseEntity;
            
        }

        /* 
         * Si no hay errores vamos a actualizar el producto recibido y devolver informacion al respecto como se requiere para una API REST
         */

         try {

            producto.setId(id);
            Producto productoModificado = productoService.save(producto);
            String mensaje = "El producto ha sido modificado exitosamente";
            responseAsMap.put("mensaje", mensaje);
            responseAsMap.put("producto", productoModificado);
            responseEntity = new ResponseEntity<Map<String, Object>>(responseAsMap, HttpStatus.OK);

         } catch (DataAccessException e) {

            String errorMessage = "El producto no se ha podido modificar y la causa mas probable es: " + e.getMostSpecificCause();
            responseAsMap.put("error", errorMessage);
            responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.INTERNAL_SERVER_ERROR);

         }

        return responseEntity;

     }

     /* 
      * Metodo para eliminar un producto dado el id
      */

      @DeleteMapping("/{id}")
      @Transactional
      @PreAuthorize("hasRole('ADMIN')") 
      public ResponseEntity<Map<String, Object>> deleteProducto(@PathVariable Integer id){

        ResponseEntity<Map<String, Object>> responseEntity = null;
        var responseAsMap = new HashMap<String, Object>();

        try {

            productoService.delete(productoService.findById(id));
            String successMessage = "El producto con id " + id + ", ha sido eliminado";
            responseAsMap.put("mensaje", successMessage);
            responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.OK);
            
        } catch (DataAccessException e) {
            
            String errorMessage = "No ha podido ser eliminado el producto cuyo id es: " + id + ", siendo la causa mas probable: " + e.getMostSpecificCause().getMessage();
            responseAsMap.put("mensaje", errorMessage);
            responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return responseEntity;

      }
      
      /*
       * Metodo que recupera la imagen de un producto, dado el codigo que tiene como prefijo el nombre de la imagen
       */

       @GetMapping("/fileDownload/{fileCode}")
       @PreAuthorize("hasRole('ADMIN') or hasRole('USER')") 
       public ResponseEntity<?> downloadFile(@PathVariable String fileCode) {

        Resource resource = null;

        try {

            resource = fileDownloadUtil.getFileAsResource(fileCode);

        } catch (IOException e) {

            return ResponseEntity
            .internalServerError()
            .build();

        }

        if (resource == null)

            return new ResponseEntity<>("Foto del producto no encontrada", HttpStatus.NOT_FOUND);

            /* 
             * Si estamos en este punto quiere decir que el fichero (imagen del producto) ha sido mostrado y podemos enviarlo como respuesta a la peticion, como un fichero adjunto en el cuerpo de la respuesta
             */

             String contentType = "application/octet-stream";
             String headerValue = "attachment; fileName=\"" + resource.getFilename() + "\"";

        return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(contentType))
        .header(HttpHeaders.CONTENT_DISPOSITION, headerValue)
        .body(resource);
       }

}
