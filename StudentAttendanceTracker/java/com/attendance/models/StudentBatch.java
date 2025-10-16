package com.attendance.models;

/**
 * Represents a student batch within a class for a specific academic year.
 * Batches are identified by name (e.g., A, B, C) and roll number range.
 */
public class StudentBatch {

    private int batchId;

    /**
     * Class ID to which this batch belongs.
     */
    private int classId;

    /**
     * Name of the batch (e.g., A, B, C).
     */
    private String batchName;

    /**
     * Starting roll number of students in this batch.
     */
    private int fromRoll;

    /**
     * Ending roll number of students in this batch.
     */
    private int toRoll;

    /**
     * Academic year to which this batch configuration applies.
     */
    private String academicYear;

    // ----------------- Getters & Setters ------------------

    public int getBatchId() {
        return batchId;
    }

    public void setBatchId(int batchId) {
        this.batchId = batchId;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public String getBatchName() {
        return batchName;
    }

    public void setBatchName(String batchName) {
        this.batchName = batchName;
    }

    public int getFromRoll() {
        return fromRoll;
    }

    public void setFromRoll(int fromRoll) {
        this.fromRoll = fromRoll;
    }

    public int getToRoll() {
        return toRoll;
    }

    public void setToRoll(int toRoll) {
        this.toRoll = toRoll;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
}
