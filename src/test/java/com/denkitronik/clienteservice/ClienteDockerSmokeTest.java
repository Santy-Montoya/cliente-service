package com.denkitronik.clienteservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// Verifica los mismos endpoints que el codelab 06 prueba con curl
// (usa H2, no necesita Docker)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClienteDockerSmokeTest {

    @Value("${local.server.port}")
    private int puerto;

    private final HttpClient http = HttpClient.newHttpClient();

    private HttpResponse<String> enviar(String metodo, String ruta, String json) throws Exception {
        HttpRequest.BodyPublisher cuerpo = (json == null)
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json);
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + puerto + ruta))
                .header("Content-Type", "application/json")
                .method(metodo, cuerpo)
                .build();
        return http.send(peticion, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void healthDevuelveUp() throws Exception {
        HttpResponse<String> respuesta = enviar("GET", "/actuator/health", null);
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("\"status\":\"UP\""));
    }

    @Test
    void listarClientesDevuelve200() throws Exception {
        assertEquals(200, enviar("GET", "/api/v1/cliente-service/clientes", null).statusCode());
    }

    @Test
    void crearClienteSinRegionDevuelve201() throws Exception {
        String json = "{\"nombre\":\"Cliente Test Reto06\",\"apellido\":\"Verificacion\","
                + "\"email\":\"reto06@test.com\",\"telefono\":\"1234567890\"}";
        HttpResponse<String> respuesta = enviar("POST", "/api/v1/cliente-service/clientes", json);
        assertEquals(201, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Cliente Test Reto06"));
    }
}
