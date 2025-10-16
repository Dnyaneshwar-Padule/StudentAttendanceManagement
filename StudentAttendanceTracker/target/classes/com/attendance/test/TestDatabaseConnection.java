package com.attendance.test;

import java.sql.Connection;
import java.sql.SQLException;

import com.attendance.utils.DatabaseConnection;

public class TestDatabaseConnection {
	
	public static void main(String[] args) {
		
		System.out.println("Trying to connect to the database...");
		Connection con = null;
		try {			
			 con = DatabaseConnection.getConnection();
			if(con != null) {
				System.out.println("Database connection is successfull !!");
			}
			else {
				System.out.println("Cannot Form database connection !!");				
			}
			
		} catch (SQLException e) {
			System.out.println("Cannot Form database connection !!");
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
		finally{
			try {
				DatabaseConnection.closeConnection(con);
				System.out.println("Connection is closed successfully !");
			}catch(Exception e){
				System.out.println("Problem while closing the connection!!");
			}
		}
		
	}

}
