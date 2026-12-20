package com.pcservice;

import com.pcservice.db.DatabaseConnection;
import com.pcservice.repository.ClientRepository;
import com.pcservice.repository.RepairOrderRepository;

public class Main {

    public static void main(String[] args) {
        DatabaseConnection.initializeDatabase();
        ClientRepository clientRepo = new ClientRepository();
        RepairOrderRepository orderRepo = new RepairOrderRepository();

        System.out.println("Clients loaded: " + clientRepo.findAll().size());
        System.out.println("Orders loaded: " + orderRepo.findAll().size());
        System.out.println("Active orders: " + orderRepo.countActiveOrders());
    }
}
