package com.bikestore.producer;

import com.bikestore.config.RabbitConfig;
import com.bikestore.model.EventLogService;
import com.bikestore.model.LogEvent;
import com.bikestore.model.Order;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OrderProducer {

    private final RabbitTemplate rabbitTemplate;
    private final EventLogService log;

    public OrderProducer(RabbitTemplate rabbitTemplate, EventLogService log) {
        this.rabbitTemplate = rabbitTemplate;
        this.log = log;
    }

    public void publicarPedido(Order order) {
        System.out.printf("[%s] [%s] PRODUCER → publicando pedido %s%n",
                LocalDateTime.now(), Thread.currentThread().getName(), order.getPedidoId());

        rabbitTemplate.convertAndSend(RabbitConfig.ORDERS_EXCHANGE, RabbitConfig.ORDERS_KEY, order);

        log.add(new LogEvent(order.getPedidoId(), LogEvent.Tipo.PRODUCER,
                "Pedido publicado → orders.queue | " + order.getProducto() + " x" + order.getCantidad()));

        System.out.printf("[%s] [%s] PRODUCER → pedido %s enviado a orders.queue%n",
                LocalDateTime.now(), Thread.currentThread().getName(), order.getPedidoId());
    }
}
