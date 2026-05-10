package com.bikestore.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Order implements Serializable {

    private String pedidoId;
    private String producto;
    private int cantidad;
    private String paymentStatus; // PENDING, PAID, FAILED

    public Order() {}

    public Order(String pedidoId, String producto, int cantidad) {
        this.pedidoId = pedidoId;
        this.producto = producto;
        this.cantidad = cantidad;
        this.paymentStatus = "PENDING";
    }

    public String getPedidoId()             { return pedidoId; }
    public void   setPedidoId(String v)     { this.pedidoId = v; }

    public String getProducto()             { return producto; }
    public void   setProducto(String v)     { this.producto = v; }

    public int    getCantidad()             { return cantidad; }
    public void   setCantidad(int v)        { this.cantidad = v; }

    public String getPaymentStatus()        { return paymentStatus; }
    public void   setPaymentStatus(String v){ this.paymentStatus = v; }

    @Override
    public String toString() {
        return "Order{pedidoId='" + pedidoId + "', producto='" + producto +
               "', cantidad=" + cantidad + ", paymentStatus='" + paymentStatus + "'}";
    }
}
