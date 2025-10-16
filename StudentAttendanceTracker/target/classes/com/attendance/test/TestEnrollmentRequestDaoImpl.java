package com.attendance.test;

import java.util.List;

import com.attendance.constants.Role;
import com.attendance.constants.Status;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.models.EnrollmentRequest;

public class TestEnrollmentRequestDaoImpl {

	public static void main(String[] args) {
		
		System.out.println("Testing EnrollmentRequestDao Implementation \n\n");
		EnrollmentRequestDao dao = new EnrollmentRequestDaoImpl();
		List<EnrollmentRequest> list = null;
		
		/*
		
		//Enrollment Request of HOD
		EnrollmentRequest request = new EnrollmentRequest();
		request.setAcademicYear("2024-2025");
		request.setUserId(7);
		request.setClassId(14);
		request.setRequestStatus(Status.PENDING);		
		if( dao.createEnrollmentRequest(request) > 0 ) {  
			System.out.println("HOD Request Created !!");
		}
		
		//Enrollment Request of Teachers
		request.setUserId(4);
		request.setClassId(15);
		request.setRequestStatus(Status.PENDING);
		if( dao.createEnrollmentRequest(request) > 0 ) {  
			System.out.println("Teacher Request Created !!");
		}
		
		request.setUserId(5);
		request.setClassId(15);
		request.setRequestStatus(Status.PENDING);
		if( dao.createEnrollmentRequest(request) > 0 ) {  
			System.out.println("Teacher Request Created !!");
		}
		
		request.setUserId(8);
		request.setClassId(14);
		request.setRequestStatus(Status.PENDING);
		if( dao.createEnrollmentRequest(request) > 0 ) {  
			System.out.println("Teacher Request Created !!");
		}
		
		//Student Request
		
		request.setUserId(9);
		request.setClassId(15);
		request.setRequestStatus(Status.PENDING);
		if( dao.createEnrollmentRequest(request) > 0 ) {  
			System.out.println("Student Request Created !!");
		}
		
		*/
		
		//dao.deleteEnrollmentRequest(6);
		//dao.deleteEnrollmentRequest(7);
		//dao.deleteEnrollmentRequest(8);
		//dao.deleteEnrollmentRequest(9);
		//dao.deleteEnrollmentRequest(10);
		
		System.out.println("Getting all enrollmentRequests ");
		list = dao.getAllEnrollmentRequests();
		for(EnrollmentRequest e : list) {
			System.out.println(e);
		}
		if(list != null)
			list.clear();
		
		
		System.out.println("\n\nGettin all pending requests");
		list = dao.getEnrollmentRequestsByStatus(Status.PENDING);
		for(EnrollmentRequest e : list) {
			dao.approveEnrollmentRequest(e.getRequestId(), 1);
			System.out.println(e);
		}
		if(list != null)
			list.clear();
		
		System.out.println("\n\nApproving all pending requests (By Admin)");
		list = dao.getEnrollmentRequestsByStatus(Status.PENDING);
		for(EnrollmentRequest e : list) {
			if(dao.approveEnrollmentRequest(e.getRequestId(), 1)) {
				System.out.println(e.getRequestId() + " is approved");
			}
			
		}
		if(list != null)
			list.clear();
		
		System.out.println("\n\nGettin all approved requests");
		list = dao.getEnrollmentRequestsByStatus(Status.APPROVED);
		for(EnrollmentRequest e : list) {
			System.out.println(e);
		}
		if(list != null)
			list.clear();

		System.out.println("\n\nChanging status from approved to rejected");
		list = dao.getAllEnrollmentRequests();
		for(EnrollmentRequest e : list) {
			if(dao.updateRequestStatus(e.getRequestId(), Status.REJECTED, 1))
					System.out.println(e.getRequestId() + " is Rejected !!");
			
		}
		if(list != null)
			list.clear();
		
		
		System.out.println("\n\nGetting all rejected requests");
		list = dao.getEnrollmentRequestsByStatus(Status.REJECTED);
		for(EnrollmentRequest e : list) {
			System.out.println(e);
		}
		if(list != null)
			list.clear();
		
		
		
		System.out.println("\n\nChanging status from rejected to pending");
		list = dao.getAllEnrollmentRequests();
		for(EnrollmentRequest e : list) {
			if(dao.updateRequestStatus(e.getRequestId(), Status.PENDING, 1))
					System.out.println(e.getRequestId() + " is Rejected !!");
			
		}
		if(list != null)
			list.clear();
		
		
		System.out.println("\n\nGetting pending requests for Principal");
		list = dao.getPendingRequestsForVerifier(Role.PRINCIPAL, null);
		for(EnrollmentRequest e : list) {
			System.out.println(e);
		}
		if(list != null)
			list.clear();
		
		System.out.println("\n\nIs principal approved : " + dao.isApproved(6));
		
		System.out.println("\n\nGetting pending requests for HOD (CO)");
		list = dao.getPendingRequestsForVerifier(Role.PRINCIPAL, 5);
		for(EnrollmentRequest e : list) {
			System.out.println(e);
		}
		if(list != null)
			list.clear();

		System.out.println("\n\nGetting pending requests for ClassTeacher (COTY)");
		list = dao.getPendingRequestsForClassTeacher(5);
		for(EnrollmentRequest e : list) {
			System.out.println(e);
		}
		if(list != null)
			list.clear();
		
		System.out.println("\n\nGetting pending requests for ClassTeacher (COSY)");
		list = dao.getPendingRequestsForClassTeacher(4);
		for(EnrollmentRequest e : list) {
			System.out.println(e);
		}
		if(list != null)
			list.clear();
		
		System.out.println("\n\nGetting enrollment request by class id (15)");
		list = dao.getEnrollmentRequestsByClassId(15);
		for(EnrollmentRequest e : list) {
			System.out.println(e);
		}
		if(list != null)
			list.clear();
		
		
	}

}
