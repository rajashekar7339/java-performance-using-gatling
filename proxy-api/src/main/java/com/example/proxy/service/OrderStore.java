package com.example.proxy.service;

import com.example.proxy.model.CreateOrderRequest;
import com.example.proxy.model.Order;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderStore {

    private static final int MAX_ORDERS = 10_000;

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Deque<String> recentOrderIds = new ArrayDeque<>();

    public Order create(CreateOrderRequest request) {
        String id = UUID.randomUUID().toString();
        Order order = new Order(id, request.product(), request.quantity(), Instant.now());
        orders.put(id, order);
        synchronized (recentOrderIds) {
            recentOrderIds.addLast(id);
            trimIfNeededLocked();
        }
        return order;
    }

    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> listRecent(int limit) {
        int effectiveLimit = Math.max(1, Math.min(limit, 100));
        List<Order> results = new ArrayList<>(effectiveLimit);
        synchronized (recentOrderIds) {
            Iterator<String> newestFirst = recentOrderIds.descendingIterator();
            while (newestFirst.hasNext() && results.size() < effectiveLimit) {
                Order order = orders.get(newestFirst.next());
                if (order != null) {
                    results.add(order);
                }
            }
        }
        return results;
    }

    public long count() {
        return orders.size();
    }

    private void trimIfNeededLocked() {
        while (recentOrderIds.size() > MAX_ORDERS) {
            String oldestId = recentOrderIds.removeFirst();
            orders.remove(oldestId);
        }
    }
}
