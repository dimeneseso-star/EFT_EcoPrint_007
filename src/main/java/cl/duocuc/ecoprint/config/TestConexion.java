package cl.duocuc.ecoprint.config;

import java.sql.Connection;

public class TestConexion {
    public static void main(String[] args) {
        try (Connection conexion = DatabaseConnection.abrirConexion()) {
            System.out.println("Conexión exitosa a la base: " + conexion.getCatalog());
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
