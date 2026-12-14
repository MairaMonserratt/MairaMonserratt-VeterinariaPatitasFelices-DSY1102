package cl.duoc.veterinaria.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class InicializadorBD {
    private static final String URL_BASE = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL_BASE, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS veterinaria_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            stmt.executeUpdate("USE veterinaria_db");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tutores (
                    rut VARCHAR(12) PRIMARY KEY,
                    nombre_completo VARCHAR(100) NOT NULL,
                    telefono VARCHAR(15) NOT NULL
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS atenciones (
                    codigo VARCHAR(10) PRIMARY KEY,
                    tipo_atencion VARCHAR(15) NOT NULL,
                    motivo VARCHAR(200) NOT NULL,
                    peso_kg DOUBLE NOT NULL,
                    estado VARCHAR(20) NOT NULL,
                    rut_tutor VARCHAR(12) NOT NULL,
                    tamano_perro VARCHAR(15) NULL,
                    requiere_antirrabica BOOLEAN NULL,
                    tipo_pelaje VARCHAR(15) NULL,
                    es_indoor BOOLEAN NULL,
                    costo_total INT NOT NULL,
                    CONSTRAINT fk_atencion_tutor FOREIGN KEY (rut_tutor)
                        REFERENCES tutores(rut) ON UPDATE CASCADE ON DELETE RESTRICT
                )
            """);

            stmt.executeUpdate("""
                INSERT IGNORE INTO tutores (rut, nombre_completo, telefono) VALUES
                ('15432876-5', 'Camila Valdés Rojas', '987654321'),
                ('18234567-8', 'Matías Soto Muñoz', '912345678')
            """);

            stmt.executeUpdate("""
                INSERT IGNORE INTO atenciones
                (codigo, tipo_atencion, motivo, peso_kg, estado, rut_tutor, tamano_perro, requiere_antirrabica, tipo_pelaje, es_indoor, costo_total)
                VALUES
                ('AT-1001', 'PERRO', 'Control anual y vacunación', 24.5, 'ATENDIDO', '15432876-5', 'GRANDE', TRUE, NULL, NULL, 33000),
                ('AT-1002', 'GATO', 'Revisión dermatológica', 4.2, 'EN_ATENCION', '18234567-8', NULL, NULL, 'LARGO', TRUE, 20000)
            """);

            System.out.println("BASE DE DATOS Y TABLAS CREADAS CORRECTAMENTE EN MYSQL.");

        } catch (Exception e) {
            System.err.println("Error al inicializar BD: " + e.getMessage());
            e.printStackTrace();
        }
    }
}