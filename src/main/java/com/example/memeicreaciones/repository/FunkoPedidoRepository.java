package com.example.memeicreaciones.repository;

import com.example.memeicreaciones.dao.FunkoPedidoDAO;
import com.example.memeicreaciones.dao.PersistenciaException;
import com.example.memeicreaciones.model.FunkoPedido;

import java.util.List;


public class FunkoPedidoRepository {
    private final FunkoPedidoDAO dao;
    public FunkoPedidoRepository(FunkoPedidoDAO dao) { this.dao = dao; }


    public List<FunkoPedido> listarTodos() throws PersistenciaException { return dao.listarTodos(); }
    public void insertar(FunkoPedido p) throws PersistenciaException { dao.insertar(p); }
    public void actualizar(FunkoPedido p) throws PersistenciaException { dao.actualizar(p); }
    public void eliminar(String codigo) throws PersistenciaException { dao.eliminar(codigo); }
    public void eliminar(FunkoPedido pedido) throws PersistenciaException {
        eliminar(pedido.getCodigo());
    }
}
