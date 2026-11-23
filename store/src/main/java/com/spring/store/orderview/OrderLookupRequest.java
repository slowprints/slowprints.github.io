package com.spring.store.orderview;

// body of POST /orders/lookup: a customer proves it's their order with the email used at checkout
public record OrderLookupRequest(String email, Integer orderId) {
}
