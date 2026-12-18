package com.example.memeicreaciones.dao;

import com.example.memeicreaciones.database.DatabaseConnection;
import com.example.memeicreaciones.model.Cliente;
import com.example.memeicreaciones.model.FunkoHumano;
import com.example.memeicreaciones.model.FunkoMascota;
import com.example.memeicreaciones.model.FunkoPedido;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FunkoPedidoDAOImpl implements FunkoPedidoDAO {
    @Override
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
                tipo = rs.getInt("id_tipo");
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"));
                if (tipo == 1)
                    listaFunkoPedidos.add(new FunkoHumano(rs.getDate("fechaReserva").toLocalDate(),
                            rs.getInt("cantFiguras"),
                            rs.getString("codigo"),
                            rs.getString("estado"),
                            cliente,
                            rs.getString("genero"),
                            rs.getInt("edad"),
                            rs.getBoolean("conCaja"),
                            rs.getBoolean("conAccesorio")));
                else if (tipo == 2)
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

    @Override
    public void insertar(FunkoPedido funkoPedido) throws PersistenciaException {
        if (funkoPedido instanceof FunkoHumano huma) {
            String sqlCliente = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)";
            String sql = "INSERT INTO pedidoporcelana (codigo,fechaReserva,cantFiguras,estado,rutCliente,id_tipo,genero,edad,conAccesorio,tipoMascota,razaMascota,conCaja) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, NULL, NULL, ?)";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement psCliente = con.prepareStatement(sqlCliente);
                 PreparedStatement ps = con.prepareStatement(sql)) {
                 con.setAutoCommit(false);

                psCliente.setString(1, huma.getCliente().getRutCliente());
                psCliente.setString(2, huma.getCliente().getNombre());
                psCliente.setString(3, huma.getCliente().getTelefono());
                psCliente.executeUpdate();

                ps.setString(1, huma.getCodigo());
                ps.setDate(2, Date.valueOf(huma.getFechaReserva()));
                ps.setInt(3, huma.getCantFiguras());
                ps.setString(4, huma.getEstado());
                ps.setString(5, huma.getCliente().getRutCliente());
                ps.setInt(6, 1);
                ps.setString(7, huma.getGenero());
                ps.setInt(8, huma.getEdad());
                ps.setBoolean(9, huma.isConAccesorio());
                ps.setBoolean(10, huma.isConCaja());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el pedido Funko Humano.");
                }
                con.commit();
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
                con.setAutoCommit(false);


                psCliente.setString(1, masc.getCliente().getRutCliente());
                psCliente.setString(2, masc.getCliente().getNombre());
                psCliente.setString(3, masc.getCliente().getTelefono());
                psCliente.executeUpdate();

                ps.setString(1, masc.getCodigo());
                ps.setDate(2, Date.valueOf(masc.getFechaReserva()));
                ps.setInt(3, masc.getCantFiguras());
                ps.setString(4, masc.getEstado());
                ps.setString(5, masc.getCliente().getRutCliente());
                ps.setInt(6, 2);
                ps.setString(7, masc.getTipoMascota());
                ps.setString(8, masc.getRazaMascota());
                ps.setBoolean(9, masc.isConCaja());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el pedido Funko Mascota.");
                }
                con.commit();

            } catch (SQLException e) {
                throw new PersistenciaException("Error al insertar pedido Funko Mascota", e);
            }

        } else {
            throw new PersistenciaException("Tipo de pedido no soportado.");
        }
    }

    @Override
    public void actualizar(FunkoPedido funkoPedido) throws PersistenciaException {
        String sqlCliente = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)";
        if (funkoPedido instanceof FunkoHumano huma) {
            String sql = "UPDATE pedidoporcelana SET fechaReserva = ?,cantFiguras = ?,estado = ?,rutCliente = ?,id_tipo = 1,genero = ?,edad = ?,conAccesorio = ?,tipoMascota = NULL,razaMascota = NULL,conCaja = ? WHERE CODIGO = ?";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement psCliente = con.prepareStatement(sqlCliente);
                 PreparedStatement ps = con.prepareStatement(sql)) {
                con.setAutoCommit(false);



                psCliente.setString(1, huma.getCliente().getRutCliente());
                psCliente.setString(2, huma.getCliente().getNombre());
                psCliente.setString(3, huma.getCliente().getTelefono());
                psCliente.executeUpdate();

                ps.setDate(1, Date.valueOf(huma.getFechaReserva()));
                ps.setInt(2, huma.getCantFiguras());
                ps.setString(3, huma.getEstado());
                ps.setString(4, huma.getCliente().getRutCliente());
                ps.setString(5, huma.getGenero());
                ps.setInt(6, huma.getEdad());
                ps.setBoolean(7, huma.isConAccesorio());
                ps.setBoolean(8, huma.isConCaja());
                ps.setString(9, huma.getCodigo());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontro pedido con codigo " + huma.getCodigo() + " para actualizar");
                }
                con.commit();

            } catch (SQLException e) {
                throw new PersistenciaException("Error al actualizar el pedido", e);
            }
        } else if (funkoPedido instanceof FunkoMascota masc) {
            String sql = "UPDATE pedidoporcelana SET fechaReserva = ?,cantFiguras = ?,estado = ?,rutCliente = ?,id_tipo = 2,genero = NULL,edad = NULL,conAccesorio = NULL,tipoMascota = ?,razaMascota = ?,conCaja = ? WHERE CODIGO = ?";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement psCliente = con.prepareStatement(sqlCliente);
                 PreparedStatement ps = con.prepareStatement(sql)) {
                con.setAutoCommit(false);


                psCliente.setString(1, masc.getCliente().getRutCliente());
                psCliente.setString(2, masc.getCliente().getNombre());
                psCliente.setString(3, masc.getCliente().getTelefono());
                psCliente.executeUpdate();

                ps.setDate(1, Date.valueOf(masc.getFechaReserva()));
                ps.setInt(2, masc.getCantFiguras());
                ps.setString(3, masc.getEstado());
                ps.setString(4, masc.getCliente().getRutCliente());
                ps.setString(5, masc.getTipoMascota());
                ps.setString(6, masc.getRazaMascota());
                ps.setBoolean(7, masc.isConCaja());
                ps.setString(8, masc.getCodigo());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontro pedido con codigo " + masc.getCodigo() + " para actualizar");
                }
                con.commit();

            } catch (SQLException e) {
                throw new PersistenciaException("Error al actualizar el pedido", e);
            }
        } else {
            throw new PersistenciaException("Tipo de pedido no soportado.");
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM pedidoporcelana WHERE codigo = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró un pedido con código " + codigo + " para eliminar");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el pedido", e);
        }
    }
}
