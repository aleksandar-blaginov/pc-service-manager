package com.pcservice;

import com.pcservice.db.DatabaseConnection;

public class Main {

    public static void main(String[] args) {
        DatabaseConnection.initializeDatabase();
        System.out.println("Hi");
    }
}
