package com.bikestore.consumer;

import com.bikestore.config.RabbitConfig;
import com.bikestore.model.EventLogService;
import com.bikestore.model.LogEvent;
import com.bikestore.model.Order;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailWorker {

    private final EventLogService log;

    public EmailWorker(EventLogService log) {
        this.log = log;
    }

    @RabbitListener(queues = RabbitConfig.PAYMENT_DONE_QUEUE)
    public void enviarEmail(Order order) {
        if (!"PAID".equals(order.getPaymentStatus())) return;

        log.add(new LogEvent(order.getPedidoId(), LogEvent.Tipo.EMAIL,
                "Email enviado — " + order.getProducto() + " x" + order.getCantidad()));
        System.out.printf("[%s] [%s] EMAIL_WORKER → EMAIL ENVIADO pedido %s%n",
                LocalDateTime.now(), Thread.currentThread().getName(), order.getPedidoId());
    }
}
