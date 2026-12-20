package com.pcservice.model;

import java.time.LocalDate;

public class RepairOrder {

    private int id;
    private int clientId;
    private String clientName;
    private String deviceType;
    private String deviceModel;
    private String problemDescription;
    private OrderStatus status;
    private double price;
    private LocalDate createdDate;

    public RepairOrder() {
    }

    public RepairOrder(int clientId, String deviceType, String deviceModel,
            String problemDescription, OrderStatus status,
            double price, LocalDate createdDate) {
        this.clientId = clientId;
        this.deviceType = deviceType;
        this.deviceModel = deviceModel;
        this.problemDescription = problemDescription;
        this.status = status;
        this.price = price;
        this.createdDate = createdDate;
    }

    public RepairOrder(int id, int clientId, String clientName, String deviceType,
            String deviceModel, String problemDescription,
            OrderStatus status, double price, LocalDate createdDate) {
        this.id = id;
        this.clientId = clientId;
        this.clientName = clientName;
        this.deviceType = deviceType;
        this.deviceModel = deviceModel;
        this.problemDescription = problemDescription;
        this.status = status;
        this.price = price;
        this.createdDate = createdDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }
}
