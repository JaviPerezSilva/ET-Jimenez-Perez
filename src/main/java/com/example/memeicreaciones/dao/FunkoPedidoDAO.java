package com.example.memeicreaciones.dao;

import com.example.memeicreaciones.model.FunkoPedido;

import java.util.List;

public interface FunkoPedidoDAO {
    List<FunkoPedido> listarTodos() throws PersistenciaException;
    void insertar(FunkoPedido funkoPedido) throws PersistenciaException;
    void actualizar(FunkoPedido funkoPedido) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}

