package connection;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Usuario {
    public String listarUsuarios() {

        // Definimos la consulta SQL que queremos ejecutar sobre la base de datos.
        String sql = "SELECT id, nombre, apellido, contrasena, correo FROM usuarios";

        // try-with-resources: abre los recursos y los cierra automáticamente al terminar.
        // Establece la conexión con la base de datos usando nuestra clase ConnectionBBDD.
        try (Connection conn = ConnectionBBDD.getConnection();
             // Prepara la sentencia SQL para evitar errores y ataques (SQL Injection).
             PreparedStatement stmt = conn.prepareStatement(sql);
             // Ejecuta la consulta y guarda los resultados en un ResultSet.
             ResultSet rs = stmt.executeQuery()) {

            // Itera por cada fila devuelta por la consulta.
            while (rs.next()) {
                // Obtiene los datos de cada columna ("id" y "nombre") y los imprime por consola.
                System.out.println(rs.getInt("id") + " - " + rs.getString("nombre"));
            }

        } catch (Exception e) {
            // Si ocurre cualquier error (conexión, SQL, lectura), se imprime la traza para depurar.
            e.printStackTrace();
        }
        return sql;
    }

    public boolean findByEmail(String EmailBuscado) {
        boolean found = true;
        String sql = "SELECT id, nombre FROM usuarios WHERE correo = ?";

        try (Connection conn = ConnectionBBDD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Sustituye el ? por el nombre que queremos buscar.
            stmt.setString(1, EmailBuscado);

            // Ejecuta la consulta SELECT.
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Si existe al menos un usuario con ese nombre...
                System.out.println("Ya existe un usuario con ese correo en la Base de datos. Pon otro");
            } else {
                System.out.println("No existe ningún usuario con el correo: " + EmailBuscado);
                found = false;

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return found;
    }

    public void insertarUsuario(String body) {
        Gson gson = new Gson();
        JsonObject jsonBody = gson.fromJson(JsonParser.parseString(body), JsonObject.class);
        String nombre = jsonBody.get("nombre").getAsString();
        String apellido = jsonBody.get("apellido").getAsString();
        String email = jsonBody.get("correo").getAsString();
        String contrasena = jsonBody.get("contrasena").getAsString();
        String sql = "INSERT INTO usuarios (nombre, apellido, correo, contrasena) VALUES (?, ?, ?, ?)";
        boolean emailExiste= findByEmail(email);
        if (!emailExiste) {
            try (Connection conn = ConnectionBBDD.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, nombre);
                stmt.setString(2, apellido);
                stmt.setString(3, email);
                stmt.setString(4, contrasena);
                stmt.executeUpdate();

                System.out.println("Usuario insertado: " + nombre);
                listarUsuarios();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public boolean comprobarUsuario(String body) {
        Gson gson = new Gson();
        JsonObject jsonBody = gson.fromJson(JsonParser.parseString(body), JsonObject.class);
        String correo = jsonBody.get("correo").getAsString();
        String contrasena = jsonBody.get("contrasena").getAsString();
        String sql = "SELECT * FROM usuarios WHERE correo = ? AND contrasena = ?";

        try (Connection conn = ConnectionBBDD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, correo);
            stmt.setString(2, contrasena);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Usuario encontrado: " + rs.getString("nombre"));
                    return true;
                } else {
                    System.out.println("Correo o contraseña incorrecta");
                    return false;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void deleteByName(String nombre) {

        String sql = "DELETE FROM usuarios WHERE nombre = ?";

        try (Connection conn = ConnectionBBDD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Sustituye el ? por el nombre del usuario a borrar.
            stmt.setString(1, nombre);

            // Ejecuta el DELETE y devuelve cuántas filas se eliminaron.
            int filas = stmt.executeUpdate();

            if (filas > 0) {
                System.out.println("Usuario eliminado: " + nombre);
                listarUsuarios();
            } else {
                System.out.println("No existe ningún usuario con el nombre: " + nombre);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void actualizarUsuario(String nombreActual, String nombreNuevo) {

        String sql = "UPDATE usuarios SET nombre = ? WHERE nombre = ?";

        try (Connection conn = ConnectionBBDD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nombreNuevo);   // Nuevo nombre
            stmt.setString(2, nombreActual);  // Nombre que buscamos para actualizar

            int filas = stmt.executeUpdate(); // Ejecuta el UPDATE

            if (filas > 0) {
                System.out.println("Nombre actualizado de '" + nombreActual + "' a '" + nombreNuevo + "'.");
                listarUsuarios();
            } else {
                System.out.println("No existe ningún usuario con el nombre: " + nombreActual);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
