package com.attendance.utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class InsertAllSubjectsIntoDatabase {

	static final String DB_USER = "dnyaneshwar";
	static final String DB_PASSWORD = "root@3121";
	static final String DB_URL = "jdbc:postgresql://localhost/mit_database";
	static final String SQL = "INSERT INTO subjects(subject_code,subject_name) VALUES(?,?)";
	
	public static void main(String[] args) {
		Connection con = null;
		PreparedStatement ps = null;
		
		try {
			
			//Load Driver
			Class.forName("org.postgresql.Driver");
			
			//Form Connection
			con = DriverManager.getConnection(DB_URL, DB_USER,DB_PASSWORD);
			ps = con.prepareStatement(SQL);
			
			try(
					FileReader fr = new FileReader("src/main/resources/data/subjectsData.txt");
					BufferedReader reader = new BufferedReader(fr);
				){
				
				String line = null;
				
				
				while( (line = reader.readLine()) != null ) {
					
					try {
						
						if(line.contains(":")) {
							
							String[] tokens = line.split(":");
							String subject_code = tokens[0].trim();
							String subject = tokens[1].trim();
							
							try {
								
								ps.setString(1, subject_code);
								ps.setString(2, subject);
								
								if(ps.executeUpdate() == 1) {
									System.out.println(subject_code + " : " + subject + " is inserted !!");
								}
								else {
									System.out.println(subject_code + " : " + subject + " is not inserted !!");
								}
																
							}catch(Exception e){
								System.err.println(subject_code + " : " + subject + " already exists !");
								//System.err.println("While Adding Record .....");
							}
							
						}
						
					}catch(Exception e) {
						System.err.println("While Reading ......");
					}
					
				}
					
				
				
			}catch(Exception e) {
				System.err.println("While File Operation ....");
				e.printStackTrace();
			}
			
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		finally {
			try {
				con.close();
			}catch(Exception e) {
				e.printStackTrace();
			}
		}
		
	}

}
