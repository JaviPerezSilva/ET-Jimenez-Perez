package com.example.memeicreaciones.dao;

import com.example.memeicreaciones.database.DatabaseConnection;
import com.example.memeicreaciones.model.Cliente;
import com.example.memeicreaciones.model.FunkoHumano;
import com.example.memeicreaciones.model.FunkoMascota;
import com.example.memeicreaciones.model.FunkoPedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FunkoPedidoDAO {
    public List<FunkoPedido> listarTodos() throws PersistenciaException {
        List<FunkoPedido> listaFunkoPedidos = new ArrayList<>();
        String sql = "SELECT p.codigo, p.fechaReserva, p.cantFiguras, p.estado, p.id_tipo,\n" +
                     "p.genero, p.edad, p.conAccesorio, p.tipoMascota, p.razaMascota, p.conCaja,\n" +
                     "c.rut, c.nombre, c.telefono\n" +
                     "FROM pedidoporcelana p\n" +
                     "JOIN cliente c ON c.rut = p.rutCliente\n" +
                     "ORDER BY p.codigo\n";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int tipo;
            while (rs.next()) {
                tipo= rs.getInt("id_tipo");
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"));
                if (tipo ==1)
                    listaFunkoPedidos.add(new FunkoHumano(rs.getDate("fechaReserva").toLocalDate(),
                            rs.getInt("cantFiguras"),
                            rs.getString("codigo"),
                            rs.getString("estado"),
                            cliente,
                            rs.getString("genero"),
                            rs.getInt("edad"),
                            rs.getBoolean("conAccesorio"),
                            rs.getBoolean("conCaja")));
                else if (tipo==2)
                    listaFunkoPedidos.add(new FunkoMascota(rs.getDate("fechaReserva").toLocalDate(),
                            rs.getInt("cantFiguras"),
                            rs.getString("codigo"),
                            rs.getString("estado"),
                            cliente,
                            rs.getString("tipoMascota"),
                            rs.getString("razaMascota"),
                            rs.getBoolean("conCaja")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los productos desde la base de datos", e);
        }
        return listaFunkoPedidos;
    }
}
