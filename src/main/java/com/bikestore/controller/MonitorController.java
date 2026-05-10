package com.bikestore.controller;

import com.bikestore.config.RabbitConfig;
import com.bikestore.model.EventLogService;
import com.bikestore.model.LogEvent;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MonitorController {

    private final EventLogService eventLog;
    private final AmqpAdmin amqpAdmin;

    public MonitorController(EventLogService eventLog, AmqpAdmin amqpAdmin) {
        this.eventLog  = eventLog;
        this.amqpAdmin = amqpAdmin;
    }

    @GetMapping("/events")
    public List<LogEvent> eventos() {
        return eventLog.getLast(50);
    }

    @GetMapping("/queues")
    public Map<String, Integer> colas() {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("orders.queue",       mensajes(RabbitConfig.ORDERS_QUEUE));
        m.put("payment.done.queue", mensajes(RabbitConfig.PAYMENT_DONE_QUEUE));
        m.put("orders.dlq",         mensajes(RabbitConfig.DLQ_QUEUE));
        return m;
    }

    @GetMapping("/stats")
    public Map<String, Integer> stats() {
        return eventLog.getStats();
    }

    private int mensajes(String nombre) {
        QueueInformation info = amqpAdmin.getQueueInfo(nombre);
        return info != null ? info.getMessageCount() : 0;
    }
}
