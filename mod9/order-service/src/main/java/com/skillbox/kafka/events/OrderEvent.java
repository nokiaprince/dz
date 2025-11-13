package com.skillbox.kafka.events;

public class OrderEvent {
    private String product;
    private Integer quantity;

    public OrderEvent() {}

    public OrderEvent(String product, Integer quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
