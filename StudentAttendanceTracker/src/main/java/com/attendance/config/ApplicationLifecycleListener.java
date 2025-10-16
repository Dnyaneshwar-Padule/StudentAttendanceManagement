package com.attendance.config;

import com.attendance.utils.DatabaseConnection;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class ApplicationLifecycleListener implements ServletContextListener {

	/*
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("Server started - initializing app...");
        // You can load configs or initialize services here.
    }
    */
  
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Closing all connections...");
        DatabaseConnection.closeAllConnections();
    }
}
