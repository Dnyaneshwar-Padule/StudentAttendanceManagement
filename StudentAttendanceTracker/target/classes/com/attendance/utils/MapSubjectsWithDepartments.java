package com.attendance.utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

/*
 * ===========================================
 * 
 * DON'T EXECUTE MORE THAN ONE TIME........
 * 
 * ==========================================
 * 
 */

public class MapSubjectsWithDepartments {

	static final String DB_USER = "dnyaneshwar";
	static final String DB_PASSWORD = "root@3121";
	static final String DB_URL = "jdbc:postgresql://localhost/mit_database";
	static final String SQL = "INSERT INTO DepartmentSubjects (department_id, subject_code, semester)\r\n"
			+ "VALUES (?, ?, ?)";
	
		// 1 -> DepartmentID
		//2 -> DepartmentID
		// 3-> class (FY,SY,TY)
		//4 -> subject_code
	
	public static void main(String[] args) {
		Connection con = null;
		PreparedStatement ps = null;
		
		try {
			
			//Load Driver
			Class.forName("g.postgresql.Driver");
			
			//Form Connection
			con = DriverManager.getConnection(DB_URL, DB_USER,DB_PASSWORD);
			ps = con.prepareStatement(SQL);
			
			try(
					FileReader fr = new FileReader("src/main/resources/data/subjectsData.txt");
					BufferedReader reader = new BufferedReader(fr);
				){
				
				String line = null;
				int departmentId = 0;
				String semester = null;
				String subject_code = null;
				
				while( (line = reader.readLine()) != null ) {
					
						
					try {
						
						if(line.contains("=")) {
							//System.out.println(line.split(".")[0] + line.split(".")[1]);
							try {
								departmentId =  Integer.parseInt(line.split("=")[0].trim()) ;								
							}
							catch (Exception e) {
								System.err.println("While parsing DepartmentID : " + line);
								departmentId = 0;
							}
						}
						else if (
								line.trim().equalsIgnoreCase("First Semester") ||
								line.trim().equalsIgnoreCase("Second Semester") ||
								line.trim().equalsIgnoreCase("Third Semester") ||
								line.trim().equalsIgnoreCase("Fourth Semester") ||
								line.trim().equalsIgnoreCase("Fifth Semester") ||
								line.trim().equalsIgnoreCase("Sixth Semester") 
								) {
							
							if(line.trim().equalsIgnoreCase("First Semester")) {
								semester = "1";
							}
							else if (line.trim().equalsIgnoreCase("Second Semester")) {
								semester = "2";
							}
							else if (line.trim().equalsIgnoreCase("Third Semester")) {
								semester = "3";
							}
							else if (line.trim().equalsIgnoreCase("Fourth Semester")) {
								semester = "4";
							}
							else if (line.trim().equalsIgnoreCase("Fifth Semester")) {
								semester = "5";
							}
							else if (line.trim().equalsIgnoreCase("Sixth Semester")) {
								semester = "6";
							}
							
						}
						else if( line.contains(":") ) {
							subject_code = line.trim().split(":")[0];
							
							//Insert Record
							
							try {
								
								ps.setInt(1, departmentId);
								ps.setString(2, subject_code);
								ps.setString(3, semester);
								
								System.out.println(ps.toString());
								
								if(ps.executeUpdate() == 1 ) {
									System.out.println("Data Inserted Successfully !! " + line);
								}
								
							}
							catch(Exception e) {
								System.err.println("While Inserting Record...." + e.getMessage());
							}
							
						}
						
											
					}catch(Exception e) {
						System.err.println("While Reading or computing ......");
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

/*
 * select subject_name from subject where subject_code in ( 
 select subject_code from Department_Subject where department_id = 5 and class_id = (select class_id from classes where class_name = 'TY' and department_id = 5)
 );
 
 select distinct s.subject_code, s.subject_name, d.department_name
 from subject as s, department as d, Department_Subject as ds
 where s.subject_code = ds.subject_code
 and d.department_id = ds.department_id
 order by d.department_name;
 
 
 INSERT INTO Departments (department_name) VALUES
     ('Mechanical Engineering'),
     ('Civil Engineering'),
     ('Automobile Engineering'),
     ('Electrical Engineering'),
     ('Computer Engineering'),
     ('Electronics and Telecommunication Engineering'),
     ('Industrial Electronics Engineering'),
     ('Production Technology'),
     ('Information Technology'),
     ('Chemical Engineering'),
     ('Textile Technology'),
     ('Artificial Intelligence and Machine Learning');
 
 
 * */

