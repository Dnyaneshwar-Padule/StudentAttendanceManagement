package com.attendance.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.attendance.config.DBConfig;

/**
 * Utility class for obtaining database connections
 */

public class DatabaseConnection {

	// Keep track of open connections for cleanup
	private static final List<Connection> OPEN_CONNECTIONS = new ArrayList<>();
	
	static {
		//Registering the Database Driver
		try {
			Class.forName(DBConfig.DB_DRIVER);
		} catch (ClassNotFoundException e) {
			//Problem while Registering the Database Driver
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
	}
	
    
 
    
    /**
     * Get a database connection
     * @return A database connection
     * @throws SQLException If there's an error connecting to the database
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = null;
        
        try{

        	conn = DriverManager.getConnection(DBConfig.DB_URL, DBConfig.DB_USER, DBConfig.DB_PASS);           
        	
        }catch (SQLException e) {
        	System.out.println(e.getMessage());
        	e.printStackTrace();
            return conn;
        }
 
        
        // Track this connection for cleanup
        synchronized (OPEN_CONNECTIONS) {
            OPEN_CONNECTIONS.add(conn);
        }
        
        return conn;
    }
    
    /**
     * Close a database connection
     * @param conn The connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                // Remove from tracked connections
                synchronized (OPEN_CONNECTIONS) {
                    OPEN_CONNECTIONS.remove(conn);
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Close all open database connections
     * Used during application shutdown
     */
    public static void closeAllConnections() {
        synchronized (OPEN_CONNECTIONS) {
            
            // Create a copy to avoid concurrent modification
            List<Connection> connectionsCopy = new ArrayList<>(OPEN_CONNECTIONS);
            for (Connection conn : connectionsCopy) {
                closeConnection(conn);
            }
            
            // Clear the list even if some failed to close
            OPEN_CONNECTIONS.clear();
        }
    }
	
	
}
