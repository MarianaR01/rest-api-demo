package com.example.services;

import java.util.List;

import com.example.entities.Presentacion;

public interface PresentacionService {
    List<Presentacion> findAll();
    void save(Presentacion presentacion);
    Presentacion findById(int id);
}
