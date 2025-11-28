package com.fila.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ClienteFila implements Serializable {

    private String token;
    private String nombre;
    private String email;
    private String evento;
    private LocalDateTime fechaIngreso;

    private boolean atendido;
    private boolean compraRealizada;
    private boolean compraRechazada;

    private double saldo;

    public ClienteFila() { }

    public ClienteFila(String token,
                       String nombre,
                       String email,
                       String evento,
                       LocalDateTime fechaIngreso,
                       double saldoInicial) {
        this.token = token;
        this.nombre = nombre;
        this.email = email;
        this.evento = evento;
        this.fechaIngreso = fechaIngreso;
        this.saldo = saldoInicial;

        this.atendido = false;
        this.compraRealizada = false;
        this.compraRechazada = false;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEvento() { return evento; }
    public void setEvento(String evento) { this.evento = evento; }

    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDateTime fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public boolean isAtendido() { return atendido; }
    public void setAtendido(boolean atendido) { this.atendido = atendido; }

    public boolean isCompraRealizada() { return compraRealizada; }
    public void setCompraRealizada(boolean compraRealizada) { this.compraRealizada = compraRealizada; }

    public boolean isCompraRechazada() { return compraRechazada; }
    public void setCompraRechazada(boolean compraRechazada) { this.compraRechazada = compraRechazada; }

    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
}
