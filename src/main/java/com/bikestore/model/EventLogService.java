package com.bikestore.model;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class EventLogService {

    private static final int MAX = 200;
    private final Deque<LogEvent> events = new ArrayDeque<>();

    private final Map<LogEvent.Tipo, AtomicInteger> counters = new ConcurrentHashMap<>();

    public EventLogService() {
        for (LogEvent.Tipo t : LogEvent.Tipo.values()) {
            counters.put(t, new AtomicInteger(0));
        }
    }

    public synchronized void add(LogEvent event) {
        if (events.size() >= MAX) events.pollFirst();
        events.addLast(event);
        counters.get(event.getTipo()).incrementAndGet();
    }

    public synchronized List<LogEvent> getLast(int n) {
        List<LogEvent> list = new ArrayList<>(events);
        int from = Math.max(0, list.size() - n);
        return list.subList(from, list.size());
    }

    public Map<String, Integer> getStats() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        for (LogEvent.Tipo t : LogEvent.Tipo.values()) {
            stats.put(t.name(), counters.get(t).get());
        }
        return stats;
    }
}
