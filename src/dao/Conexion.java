/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Cristhofer Rojas
 */
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {

    private static final String URL_POR_DEFECTO = "jdbc:postgresql://localhost:5432/motorcorp_oficial";
    private static final String USUARIO_POR_DEFECTO = "postgres";
    private static final String CLAVE_POR_DEFECTO = "";

    private static final Properties CONFIG = cargarArchivo();

    private final String URL = valor("MOTORCORP_DB_URL", "db.url", URL_POR_DEFECTO);
    private final String USUARIO = valor("MOTORCORP_DB_USUARIO", "db.usuario", USUARIO_POR_DEFECTO);
    private final String CLAVE = valor("MOTORCORP_DB_CLAVE", "db.clave", CLAVE_POR_DEFECTO);

    /** Lee config.properties una sola vez (si existe junto al programa). */
    private static Properties cargarArchivo() {
        Properties p = new Properties();
        File archivo = new File("config.properties");
        if (archivo.isFile()) {
            try (InputStream in = new FileInputStream(archivo)) {
                p.load(in);
            } catch (IOException e) {
                System.out.println("No se pudo leer config.properties, se usan los valores por defecto: " + e.getMessage());
            }
        }
        return p;
    }

    private static String valor(String variableEntorno, String claveArchivo, String porDefecto) {
        String v = System.getenv(variableEntorno);
        if (v != null && !v.isEmpty()) {
            return v;
        }
        return CONFIG.getProperty(claveArchivo, porDefecto);
    }

    /** URL en uso (útil para diagnóstico; no incluye la clave). */
    public String getUrl() {
        return URL;
    }

    public Connection conectar() {
        Connection con = null;
        try {
            Class.forName("org.postgresql.Driver");
            con = DriverManager.getConnection(URL, USUARIO, CLAVE);

        } catch (ClassNotFoundException e) {
            System.out.println("Error: No se encontró el driver de PostgreSQL.");
        } catch (SQLException e) {
            System.out.println("Error al conectar con la base de datos: " + e.getMessage());
        }
        return con;
    }

    public static void main(String[] args) {
        Conexion prueba = new Conexion();
        Connection c = prueba.conectar();
        System.out.println(c != null
                ? "Conexión exitosa a " + prueba.getUrl()
                : "No se pudo conectar a " + prueba.getUrl());
    }
}