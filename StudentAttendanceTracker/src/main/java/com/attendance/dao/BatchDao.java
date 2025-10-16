package com.attendance.dao;

import java.sql.SQLException;
import java.util.List;

import com.attendance.models.StudentBatch;
import com.attendance.models.StudentEnrollment;

public interface BatchDao {

	boolean addBatch(StudentBatch batch);

	List<StudentBatch> getBatchesByClassId(int classId) throws SQLException;

	boolean deleteBatch(int batchId);

	boolean updateBatch(StudentBatch batch);

	StudentBatch getBatchOfTheStudent(StudentEnrollment student);

	boolean batchExists(String batchName, int classId) throws SQLException;

	List<StudentBatch> getAllBatches() throws SQLException;

	List<StudentBatch> getBatchesByTeacherId(int teacherId) throws SQLException;

	StudentBatch findById(int batchId);

	boolean isValidBatch(StudentBatch batch) throws SQLException;

}
