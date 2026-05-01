package com.nexacity.server.event;

import com.nexacity.server.entity.Order;

public record OrderStatusChangedEvent(Order order) {}
