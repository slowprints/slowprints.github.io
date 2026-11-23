package com.spring.store.email;

// published by checkout; triggers the confirmation email once the order is saved
public record OrderPlacedEvent(int orderId) {
}
