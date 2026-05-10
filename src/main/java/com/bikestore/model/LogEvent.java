package com.bikestore.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogEvent {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public enum Tipo { PRODUCER, PAYMENT_OK, PAYMENT_FAIL, EMAIL, DLQ }

    private final String timestamp;
    private final String pedidoId;
    private final Tipo tipo;
    private final String mensaje;

    public LogEvent(String pedidoId, Tipo tipo, String mensaje) {
        this.timestamp = LocalDateTime.now().format(FMT);
        this.pedidoId  = pedidoId;
        this.tipo      = tipo;
        this.mensaje   = mensaje;
    }

    public String getTimestamp() { return timestamp; }
    public String getPedidoId()  { return pedidoId; }
    public Tipo   getTipo()      { return tipo; }
    public String getMensaje()   { return mensaje; }
}
