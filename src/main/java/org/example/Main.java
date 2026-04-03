package org.example;

public class Main {
    public static void main(String[] args) {
        ConsoleApp app = new ConsoleApp();
        app.start();
        HibernateUtil.shutdown();
    }
}