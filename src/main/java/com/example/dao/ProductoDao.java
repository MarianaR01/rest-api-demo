package com.example.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.entities.Producto;

@Repository
public interface ProductoDao extends JpaRepository<Producto, Integer> {

    /**
     * Vamos a necesitar tres metodos personalizados
     * que traigan la presentacion en una sola consulta, que es mas eficiente, 
     * que primero traer el producto y luego una subconsulta para traer la presentacion
     * que es lo que por defecto ocurriría por haber establecido el fectType a LAZY
     * 
     * Y los metodos personalizados serian los siguientes:
     * 
     * 1- Recuperar los productos paginados, es decir, de 10 en 10, de 20 en 20, etc.
     * 2- Recuperar los productos ordenados, sin paginacion. Ordenados por el nombre, 
     *    por ejemplo, o cualquier otro criterio (stock, por ejemplo)
     * 3- Dado el id de un producto, recupere el producto con su presentacion correspondiente
     * 
     * Para implementar los metodos anteriores vamos a utilizar el lenguaje HQL 
     * (Hibernate Query Language), que es muy similar el SQL pero lo que se consulta son 
     * las entidades, en lugar de las tablas de la base de datos
     */

    @SuppressWarnings("null")
    // 1- Metodo que recupera los productos paginados
    @Query(value = "select p from Producto p left join fetch p.presentacion",
     countQuery = "select count(p) from Producto p left join p.presentacion")
    public Page<Producto> findAll(Pageable pageable);

    // 2- Metodo que recupera los productos ordenados, sin paginacion
    @SuppressWarnings("null")
    @Query(value = "select p from Producto p left join fetch p.presentacion")
    public List<Producto> findAll(Sort sort);

    // 3- Metodo que dado el id de un producto, me recupera el producto
    // con su presentacion correspondiente
    @Query(value = "select p from Producto p left join fetch p.presentacion where p.id = :id")
    public Producto findById(int id);

}
