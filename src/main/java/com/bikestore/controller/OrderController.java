package com.bikestore.controller;

import com.bikestore.model.Order;
import com.bikestore.producer.OrderProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderProducer orderProducer;

    public OrderController(OrderProducer orderProducer) {
        this.orderProducer = orderProducer;
    }

    @PostMapping
    public ResponseEntity<String> crearPedido(@RequestBody Order order) {
        if (order.getPedidoId() == null || order.getPedidoId().isBlank()) {
            order.setPedidoId(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        orderProducer.publicarPedido(order);
        return ResponseEntity.accepted()
                .body("Pedido " + order.getPedidoId() + " recibido y enviado a procesar.");
    }
}
