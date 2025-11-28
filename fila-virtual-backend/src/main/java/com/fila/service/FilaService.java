package com.fila.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fila.model.ClienteFila;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class FilaService {

    private final List<ClienteFila> fila = new ArrayList<>();
    private final Map<String, ClienteFila> indicePorToken = new HashMap<>();

    private static final Map<String, Double> PRECIOS_EVENTO = Map.of(
            "Entrada general", 20000.0,
            "Campo VIP", 35000.0,
            "Early Access + Campo VIP", 50000.0
    );

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");

    private static final String ARCHIVO_FILA = "fila.json";

    private final ObjectMapper mapper;

    public FilaService() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        cargarFilaDesdeArchivo();
    }

    public boolean emailValido(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public ClienteFila agregarCliente(String nombre, String email, String evento, double saldoInicial) {
        String token = UUID.randomUUID().toString();

        ClienteFila c = new ClienteFila(
                token,
                nombre,
                email,
                evento,
                LocalDateTime.now(),
                saldoInicial
        );

        fila.add(c);
        indicePorToken.put(token, c);
        guardarFilaEnArchivo();
        return c;
    }

    public ClienteFila buscarPorToken(String token) {
        return indicePorToken.get(token);
    }

    public List<ClienteFila> obtenerFilaOrdenadaNoAtendidos() {
        return fila.stream()
                .filter(c -> !c.isAtendido())
                .sorted(Comparator.comparing(ClienteFila::getFechaIngreso))
                .collect(Collectors.toList());
    }

    private double obtenerPrecio(String evento) {
        return PRECIOS_EVENTO.getOrDefault(evento, 0.0);
    }

    public Map<String, Object> procesarCompraSiguiente() {
        Map<String, Object> r = new HashMap<>();

        ClienteFila cliente = fila.stream()
                .filter(c -> !c.isAtendido())
                .sorted(Comparator.comparing(ClienteFila::getFechaIngreso))
                .findFirst()
                .orElse(null);

        if (cliente == null) {
            r.put("mensaje", "No hay nadie en la fila");
            return r;
        }

        double precio = obtenerPrecio(cliente.getEvento());

        if (cliente.getSaldo() >= precio) {
            cliente.setSaldo(cliente.getSaldo() - precio);
            cliente.setCompraRealizada(true);
            cliente.setAtendido(true);

            r.put("mensaje", "Compra realizada con éxito");
            r.put("cliente", cliente);
            r.put("precio", precio);
            r.put("saldoRestante", cliente.getSaldo());
        } else {
            cliente.setCompraRechazada(true);
            cliente.setAtendido(true);

            r.put("mensaje", "Compra rechazada (saldo insuficiente)");
            r.put("cliente", cliente);
            r.put("precio", precio);
            r.put("saldoDisponible", cliente.getSaldo());
        }

        guardarFilaEnArchivo();
        return r;
    }

    public int obtenerPosicionEnFila(String token) {
        List<ClienteFila> ordenada = obtenerFilaOrdenadaNoAtendidos();
        for (int i = 0; i < ordenada.size(); i++) {
            if (ordenada.get(i).getToken().equals(token)) {
                return i + 1;
            }
        }
        return -1;
    }

    public Optional<ClienteFila> buscarCompraRealizadaPorEmailYEvento(String email, String evento) {
        return fila.stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email))
                .filter(c -> c.getEvento().equalsIgnoreCase(evento))
                .filter(ClienteFila::isCompraRealizada)
                .findFirst();
    }

    private void guardarFilaEnArchivo() {
        try {
            mapper.writeValue(new File(ARCHIVO_FILA), fila);
        } catch (Exception e) {
            System.err.println("Error al guardar JSON: " + e.getMessage());
        }
    }

    private void cargarFilaDesdeArchivo() {
        try {
            if (!Files.exists(Paths.get(ARCHIVO_FILA))) {
                return;
            }

            List<ClienteFila> lista = mapper.readValue(
                    new File(ARCHIVO_FILA),
                    new TypeReference<List<ClienteFila>>() {}
            );

            fila.clear();
            fila.addAll(lista);

            indicePorToken.clear();
            for (ClienteFila c : lista) {
                indicePorToken.put(c.getToken(), c);
            }
        } catch (IOException e) {
            System.err.println("Error al leer JSON: " + e.getMessage());
        }
    }

    public boolean eliminarClientePorToken(String token) {
        int tamanioAntes = fila.size();
        fila.removeIf(c -> c.getToken().equals(token));
        boolean eliminado = fila.size() < tamanioAntes;

        if (eliminado) {
            guardarFilaEnArchivo();
        }

        return eliminado;
    }

    public Optional<ClienteFila> buscarCompraRealizadaPorEmail(String email) {
        return fila.stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email))
                .filter(ClienteFila::isCompraRealizada)
                .findFirst();
    }

    public double obtenerPrecioEntrada(String tipoEntrada) {
        return obtenerPrecio(tipoEntrada);
    }
}