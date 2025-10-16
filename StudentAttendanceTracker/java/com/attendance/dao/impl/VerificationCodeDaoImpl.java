package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.attendance.dao.VerificationCodeDao;
import com.attendance.models.VerificationCode;
import com.attendance.utils.DatabaseConnection;

public class VerificationCodeDaoImpl implements VerificationCodeDao {

    @Override
    public boolean create(VerificationCode verificationCode) {
        String sql = "INSERT INTO verification_codes (email, otp, expiry_date) " +
                     "VALUES (?, ?, ?) " +
                     "ON CONFLICT (email) DO UPDATE " +
                     "SET otp = EXCLUDED.otp, expiry_date = EXCLUDED.expiry_date";

        try (Connection connection = DatabaseConnection.getConnection();
        		PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, verificationCode.getEmail());
            stmt.setString(2, verificationCode.getOtp());
            stmt.setObject(3, verificationCode.getExpiryDate());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();  // Handle or log exception as necessary
            return false;
        }
    }

    @Override
    public VerificationCode getById(int id) {
    	String sql = "SELECT * FROM verification_codes WHERE id = ?";
    	
    	 try (Connection conn = DatabaseConnection.getConnection();
    			 PreparedStatement stmt = conn.prepareStatement(sql)) {
             stmt.setInt(1, id);
             ResultSet rs = stmt.executeQuery();
             rs.next();
              return mapResultSet( rs );
         } catch (SQLException e) {
             e.printStackTrace();  // Handle or log exception as necessary
             return null;
         }
    }

    @Override
    public VerificationCode getByEmail(String email) {
    	String sql = "SELECT * FROM verification_codes WHERE email = ?";
    	
   	 try (Connection conn = DatabaseConnection.getConnection();
   			 PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            rs.next();
            return mapResultSet( rs );
        } catch (SQLException e) {
            e.printStackTrace();  // Handle or log exception as necessary
            return null;
        }
    }
    
    private VerificationCode mapResultSet(ResultSet rs) {
    	if(rs == null) {
    		return null;
    	}
    	try {
    		VerificationCode verificationCode = new VerificationCode();
    		
    		verificationCode.setEmail( rs.getString("email") );
    		verificationCode.setId( rs.getInt("id") );
    		verificationCode.setExpiryDate( rs.getTimestamp("expiry_date").toLocalDateTime() );
    		verificationCode.setOtp( rs.getString("otp") );
    		
    		return verificationCode;
    	}catch(Exception e) {
    		return null;
    	}
    }
    
    /*
    public static void main(String[] args) {
		
    	VerificationCodeDaoImpl codeDaoImpl = new VerificationCodeDaoImpl();
    	
    	VerificationCode code = new VerificationCode();
    	code.setEmail("asd");
    	code.setExpiryDate(LocalDateTime.now().plusMinutes(15));
    	code.setOtp(OtpGenerator.generateOtp(6));
    	
    	System.out.println( codeDaoImpl.create(code) );
    	
    	System.out.println( codeDaoImpl.getByEmail("asd") );
    	
    	System.out.println(codeDaoImpl.getById(1));
	}
	*/
}
