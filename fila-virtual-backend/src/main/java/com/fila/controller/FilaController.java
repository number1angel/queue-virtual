package com.fila.controller;

import com.fila.dto.ClienteFilaRequest;
import com.fila.model.ClienteFila;
import com.fila.service.FilaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/fila")
@CrossOrigin(origins = "http://localhost:3000")
public class FilaController {

    private final FilaService service;

    public FilaController(FilaService service) {
        this.service = service;
    }

    @PostMapping("/unirse")
    public ResponseEntity<?> unirse(@RequestBody ClienteFilaRequest r) {
        if (!service.emailValido(r.getEmail())) {
            return ResponseEntity.badRequest().body("Email inválido");
        }

        var compraExistente = service.buscarCompraRealizadaPorEmail(r.getEmail());

        if (compraExistente.isPresent()) {
            ClienteFila c = compraExistente.get();
            double precio = service.obtenerPrecioEntrada(c.getEvento());

            return ResponseEntity.ok(Map.of(
                    "estado", "YA_TIENE_ENTRADA",
                    "nombre", c.getNombre(),
                    "email", c.getEmail(),
                    "evento", c.getEvento(),
                    "precio", precio
            ));
        }

        ClienteFila c = service.agregarCliente(
                r.getNombre(),
                r.getEmail(),
                r.getEvento(),
                r.getSaldoInicial()
        );

        int pos = service.obtenerPosicionEnFila(c.getToken());

        return ResponseEntity.ok(Map.of(
                "estado", "EN_FILA",
                "token", c.getToken(),
                "nombre", c.getNombre(),
                "email", c.getEmail(),
                "evento", c.getEvento(),
                "saldoActual", c.getSaldo(),
                "posicion", pos
        ));
    }

    @GetMapping("/estado/{token}")
    public ResponseEntity<?> estado(@PathVariable String token) {
        ClienteFila c = service.buscarPorToken(token);
        if (c == null) {
            return ResponseEntity.notFound().build();
        }

        int pos = service.obtenerPosicionEnFila(token);

        return ResponseEntity.ok(Map.of(
                "cliente", c,
                "posicion", pos
        ));
    }

    @PostMapping("/comprar-siguiente")
    public ResponseEntity<?> comprar() {
        Map<String, Object> r = service.procesarCompraSiguiente();
        return ResponseEntity.ok(r);
    }

    @PostMapping("/salir/{token}")
    public ResponseEntity<?> salirDeLaFila(@PathVariable String token) {
        boolean eliminado = service.eliminarClientePorToken(token);

        if (eliminado) {
            return ResponseEntity.ok("Cliente eliminado de la fila");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("No se encontró un cliente con ese token en la fila");
    }
}
