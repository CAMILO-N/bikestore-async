package com.bikestore.consumer;

import com.bikestore.config.RabbitConfig;
import com.bikestore.model.EventLogService;
import com.bikestore.model.LogEvent;
import com.bikestore.model.Order;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DlqWatcher {

    private final EventLogService log;

    public DlqWatcher(EventLogService log) {
        this.log = log;
    }

    @RabbitListener(queues = RabbitConfig.DLQ_QUEUE)
    public void recibirDlq(Order order) {
        log.add(new LogEvent(order.getPedidoId(), LogEvent.Tipo.DLQ,
                "3 reintentos fallidos → Dead Letter Queue"));
        System.out.printf("[%s] [%s] DLQ → pedido %s movido a dead letter queue%n",
                LocalDateTime.now(), Thread.currentThread().getName(), order.getPedidoId());
    }
}
