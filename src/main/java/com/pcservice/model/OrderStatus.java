package com.pcservice.model;

public enum OrderStatus {
    RECEIVED("Приета"),
    IN_PROGRESS("В процес"),
    READY("Готова"),
    DELIVERED("Предадена");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static OrderStatus fromLabel(String text) {
        for (OrderStatus status : values()) {
            if (status.label.equalsIgnoreCase(text)) {
                return status;
            }
        }
        return RECEIVED;
    }

    @Override
    public String toString() {
        return label;
    }
}
