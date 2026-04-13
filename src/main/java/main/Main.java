package main;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.Scanner;

import connection.ConnectionBBDD;
import connection.Usuario;
import router.RouterHandler;

public class Main {
    public static void main(String[] args) throws Exception {

        try {
            ConnectionBBDD.getConnection();
            System.out.println("Conexión correcta a PostgreSQL.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        Usuario usuario = new Usuario();

        // Llama a la función para traer los usuarios
        usuario.listarUsuarios();
        // Se crea el servior y desde qué puerto va estar escuchando
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);
        // cada vez que arranca y se pone (http://localhost:8080)
        server.createContext("/", new RouterHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("Servidor iniciado en http://localhost:8081");
    }
}