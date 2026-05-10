package com.bikestore.consumer;

import com.bikestore.config.RabbitConfig;
import com.bikestore.model.EventLogService;
import com.bikestore.model.LogEvent;
import com.bikestore.model.Order;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class PaymentWorker {

    private final RabbitTemplate rabbitTemplate;
    private final EventLogService log;
    private final Random random = new Random();

    public PaymentWorker(RabbitTemplate rabbitTemplate, EventLogService log) {
        this.rabbitTemplate = rabbitTemplate;
        this.log = log;
    }

    @RabbitListener(queues = RabbitConfig.ORDERS_QUEUE)
    public void procesarPago(Order order) {
        System.out.printf("[%s] [%s] PAYMENT_WORKER → recibido pedido %s%n",
                LocalDateTime.now(), Thread.currentThread().getName(), order.getPedidoId());

        boolean cobrado = random.nextBoolean();

        if (!cobrado) {
            log.add(new LogEvent(order.getPedidoId(), LogEvent.Tipo.PAYMENT_FAIL,
                    "Fallo en cobro — reintentando..."));
            System.out.printf("[%s] [%s] PAYMENT_WORKER → FALLO en cobro del pedido %s%n",
                    LocalDateTime.now(), Thread.currentThread().getName(), order.getPedidoId());
            throw new RuntimeException("Fallo simulado en cobro del pedido: " + order.getPedidoId());
        }

        order.setPaymentStatus("PAID");
        log.add(new LogEvent(order.getPedidoId(), LogEvent.Tipo.PAYMENT_OK,
                "Cobro exitoso → enviando a payment.done.queue"));
        System.out.printf("[%s] [%s] PAYMENT_WORKER → COBRO EXITOSO pedido %s%n",
                LocalDateTime.now(), Thread.currentThread().getName(), order.getPedidoId());

        rabbitTemplate.convertAndSend(RabbitConfig.PAYMENT_DONE_QUEUE, order);
    }
}
