package com.fila.dto;

public class ClienteFilaRequest {

    private String nombre;
    private String email;
    private String evento;
    private double saldoInicial;

    public ClienteFilaRequest() { }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEvento() { return evento; }
    public void setEvento(String evento) { this.evento = evento; }

    public double getSaldoInicial() { return saldoInicial; }
    public void setSaldoInicial(double saldoInicial) { this.saldoInicial = saldoInicial; }
}
