package com.example.memeicreaciones.dao;

import com.example.memeicreaciones.database.DatabaseConnection;
import com.example.memeicreaciones.model.Cliente;
import com.example.memeicreaciones.model.FunkoHumano;
import com.example.memeicreaciones.model.FunkoMascota;
import com.example.memeicreaciones.model.FunkoPedido;
import com.example.memeicreaciones.model.FunkoHumano;

import java.sql.*;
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
    public void insertar(FunkoPedido funkoPedido) throws PersistenciaException {
        if (funkoPedido instanceof FunkoHumano huma) {
            String sqlCliente = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)";
            String sql = "INSERT INTO pedidoporcelana (codigo,fechaReserva,cantFiguras,estado,rutCliente,id_tipo,genero,edad,conAccesorio,tipoMascota,razaMascota,conCaja) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, NULL, NULL, ?)";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement psCliente = con.prepareStatement(sqlCliente);
                 PreparedStatement ps = con.prepareStatement(sql)) {

                psCliente.setString(1, huma.getCliente().getRutCliente());
                psCliente.setString(2, huma.getCliente().getNombreCliente());
                psCliente.setString(3, huma.getCliente().getTelefonoCliente());
                psCliente.executeUpdate();

                ps.setString(1, huma.getCodigo());
                ps.setDate(2, Date.valueOf(huma.getFechaReserva()));
                ps.setInt(3, huma.getCantFiguras());
                ps.setString(4, huma.isEstado());
                ps.setString(5, huma.getCliente().getRutCliente());
                ps.setInt(6, 1);
                ps.setString(7, huma.getGenero());
                ps.setInt(8, huma.getEdad());
                ps.setBoolean(9, huma.isConAccesorio());
                ps.setBoolean(10, huma.isConCaja());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el pedido Funko Humano.");
                }
            } catch (SQLException e) {
                throw new PersistenciaException("Error al insertar pedido Funko Humano", e);
            }

        } else if (funkoPedido instanceof FunkoMascota masc) {
            String sqlCliente = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)";
            String sql = "INSERT INTO pedidoporcelana (codigo,fechaReserva,cantFiguras,estado,rutCliente,id_tipo,genero,edad,conAccesorio,tipoMascota,razaMascota,conCaja) VALUES(?, ?, ?, ?, ?, ?, NULL, NULL, NULL, ?, ?, ?)";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement psCliente = con.prepareStatement(sqlCliente);
                 PreparedStatement ps = con.prepareStatement(sql)) {

                psCliente.setString(1, masc.getCliente().getRutCliente());
                psCliente.setString(2, masc.getCliente().getNombreCliente());
                psCliente.setString(3, masc.getCliente().getTelefonoCliente());
                psCliente.executeUpdate();

                ps.setString(1, masc.getCodigo());
                ps.setDate(2, Date.valueOf(masc.getFechaReserva()));
                ps.setInt(3, masc.getCantFiguras());
                ps.setString(4, masc.isEstado());
                ps.setString(5, masc.getCliente().getRutCliente());
                ps.setInt(6, 2);
                ps.setString(7, masc.getTipoMascota());
                ps.setString(8, masc.getRazaMascota());
                ps.setBoolean(9, masc.isConCaja());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el pedido Funko Mascota.");
                }
            } catch (SQLException e) {
                throw new PersistenciaException("Error al insertar pedido Funko Mascota", e);
            }

        } else {
            throw new PersistenciaException("Tipo de pedido no soportado.");
        }
    }
    public void eliminar(String codigo) throws PersistenciaException{
        String sql = "DELETE FROM pedidoporcelana where CODIGO = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontro pedido con codigo" + codigo + "para eliminar");
            }

        }catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el pedido");}}}