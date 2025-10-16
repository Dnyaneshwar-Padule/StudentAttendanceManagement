<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ include file="/views/common/header.jsp"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Class Scheduler</title>

    <!-- Bootstrap 5.3.0 -->

    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css"/>

    <!-- jQuery -->
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
</head>
<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1">
<div class="modal fade" id="editModal" tabindex="-1" role="dialog">
  <div class="modal-dialog">
    <form id="editForm">
          <input type="hidden" name="action" value="update-timetable" id="update-timetable">
      <div class="modal-content">
        <div class="modal-header"><h5 class="modal-title">Edit Timetable</h5></div>
        <div class="modal-body">
          <input type="hidden" name="time_table_id" id="timetableId">
          <label>Day</label>
          <select id="dayOfWeek" name="day_of_week" class="form-select">
  			<option value="Monday">Monday</option>
  			<option value="Tuesday">Tuesday</option>
  			<option value="Wednesday">Wednesday</option>
  			<option value="Thursday">Thursday</option>
  			<option value="Friday">Friday</option>
  			<option value="Saturday">Saturday</option>
		</select>


          <label>Start Time</label>
          <input type="time" name="start_time" id="startTime" class="form-control">

          <label>End Time</label>
          <input type="time" name="end_time" id="endTime" class="form-control">

          <label>Subject</label>
          <select name="subject_code" id="subjectDropdown" class="form-control"></select>

          <label>Room</label>
          <input type="text" name="room" id="room" class="form-control">

          <label>Batch</label>
          <input type="text" name="batch_name" id="batchName" class="form-control">
        </div>
        <div class="modal-footer">
          <button type="submit" class="btn btn-success">Update</button>
          <button type="button" class="btn btn-secondary" data-dismiss="modal">Cancel</button>
        </div>
      </div>
    </form>
  </div>
</div>


<!-- Edit Batch Modal -->
<div class="modal fade" id="editBatchModal" tabindex="-1" aria-labelledby="editBatchModalLabel" aria-hidden="true">
  <div class="modal-dialog">
    <form id="editBatchForm">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title" id="editBatchModalLabel">Edit Batch</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="editBatchId" name="batch_id" />
          <div class="mb-3">
            <label for="editBatchName" class="form-label">Batch Name</label>
            <input type="text" class="form-control" id="editBatchName" name="batch_name" required />
          </div>
          <div class="mb-3">
            <label for="editFromRoll" class="form-label">From Roll</label>
            <input type="number" class="form-control" id="editFromRoll" name="from_roll" required />
          </div>
          <div class="mb-3">
            <label for="editToRoll" class="form-label">To Roll</label>
			<input type="number" class="form-control" id="editToRoll" name="to_roll" required />
          </div>
        </div>
        <div class="modal-footer">
          <button type="submit" class="btn btn-success">Update</button>
          <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
        </div>
      </div>
    </form>
  </div>
</div>


<div class="container mt-4">
    <h2 class="mb-4 text-center">Class Scheduler</h2>

    <!-- Create Batches -->
    <div class="card mb-4">
        <div class="card-header d-flex justify-content-between align-items-center">
            <span><i class="fas fa-layer-group"></i> Create Student Batches</span>
        </div>
        <div class="card-body">
            <form id="batchForm" class="row g-3">
            	<input type="hidden" name="action" value="add-batch" id="add-batch">
                <div class="col-md-2">
                    <label class="form-label">Batch Name</label>
                    <input type="text" class="form-control" name="batch_name" required>
                </div>
                <div class="col-md-2">
                    <label class="form-label">From Roll No.</label>
                    <input type="number" min="1" class="form-control" name="from_roll" required>
                </div>
                <div class="col-md-2">
                    <label class="form-label">To Roll No.</label>
                    <input type="number" min="2" class="form-control" name="to_roll" required>
                </div>
                <div class="col-md-3 d-flex align-items-end">
                    <button type="submit" class="btn btn-primary w-100">Add Batch</button>
                </div>
            </form>

            <!-- Batches List -->
            <div class="table-responsive mt-3">
                <table class="table table-bordered table-sm align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>Batch</th>
                            <th>From Roll No.</th>
                            <th>To Roll No.</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody id="batchTable">
                        <!-- Filled via JS -->
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Create Timetable -->
    <div class="card">
        <div class="card-header d-flex justify-content-between align-items-center">
            <span><i class="fas fa-calendar-plus"></i> Create Timetable</span>
        </div>
        <div class="card-body">
            <form id="timetableForm" class="row g-3">
            	<input type="hidden" name="action" value="add-timetable" id="add-timetable">
                <div class="col-md-2">
                    <label class="form-label">Day</label> 
                    <select class="form-select" name="day_of_week" required>
                        <option value="" disabled selected>Select Day</option>
                        <option value="Monday">Monday</option>
                        <option value="Tuesday">Tuesday</option>
                        <option value="Wednesday">Wednesday</option>
                        <option value="Thursday">Thursday</option>
                        <option value="Friday">Friday</option>
                        <option value="Saturday">Saturday</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label">Start Time</label>
                    <input type="time" class="form-control" name="start_time" required>
                </div>
                <div class="col-md-2">
                    <label class="form-label">End Time</label>
                    <input type="time" class="form-control" name="end_time" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Subject</label>
                    <select class="form-select" name="subject_code" id="subjectDropdown1" required>
                        <!-- Populated dynamically -->
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label">Room</label>
                    <input type="text" class="form-control" name="room" required>
                </div>
                <div class="col-md-1">
                    <label class="form-label">Batch</label>
                    <input type="text" class="form-control" name="batch_name" placeholder="Optional">
                </div>
                <div class="col-md-3 d-flex align-items-end">
                    <button type="submit" class="btn btn-success w-100">Add Period</button>
                </div>
            </form>

            <!-- Timetable List -->
            <div class="table-responsive mt-3">
                <table class="table table-bordered table-sm align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>Day</th>
                            <th>Start Time</th>
                            <th>End Time</th>
                            <th>Subject</th>
                            <th>Teacher</th>
                            <th>Room</th>
                            <th>Batch</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody id="timetableTable">
                        <!-- Filled via JS -->
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
</main>
<script>
$(document).ready(function() {
    // Fetch data initially
    refreshBatchTable();
    refreshTimetableTable();

    // Handle Batch Form Submit
    $('#batchForm').on('submit', function(e) {
        e.preventDefault();
        $.post('<%=request.getContextPath()%>/classSchedular',
        	$(this).serialize(), function() {
            $('#batchForm')[0].reset();
            refreshBatchTable();
        });
    });

    // Handle Timetable Form Submit
    $('#timetableForm').on('submit', function(e) {
        e.preventDefault();
        $.post('<%=request.getContextPath()%>/classSchedular', 
        	$(this).serialize(), function() {
            $('#timetableForm')[0].reset();
            refreshTimetableTable();
        });
    });

    // Refresh functions
    function refreshBatchTable() {
        $.get('<%=request.getContextPath()%>/get-batches', 
        	function(data) {
            $('#batchTable').html(data);
        });
    }

    function refreshTimetableTable() {
        $.get('<%=request.getContextPath()%>/get-timetables', function(data) {
            $('#timetableTable').html(data);
        });
    }

    // Delegate delete actions
   	$('#batchTable').on('click', '.delete-batch', function() {
    	const batchId = $(this).data('id');
    	$.post('<%=request.getContextPath()%>/classSchedular', 
        	{ 
            	action: 'delete-batch',
            	batch_id: batchId 
        	}, 
        refreshBatchTable
    	);
	});


   	$('#timetableTable').on('click', '.delete-timetable', function() {
   	    const timeTableId = $(this).data('id');
   	    $.post('<%=request.getContextPath()%>/classSchedular', 
   	        { 
   	            action: 'delete-timetable',
   	         	time_table_id: timeTableId 
   	        }, 
   	        refreshTimetableTable
   	    );
   	});
   	
 // When Edit button is clicked
 $(document).on("click", ".edit-timetable", function () {
        const timetableId = $(this).data("id");
 
        $.get('<%=request.getContextPath()%>/get-timetable-by-id?timetableId=' + timetableId, function(data) {
        	$('#editModal').modal('show');
            $('#editForm #dayOfWeek').val(data.dayOfWeek);
            $('#editForm #startTime').val(data.startTime);
            $('#editForm #endTime').val(data.endTime);
            $('#editForm #subjectDropdown').val(data.subjectCode);
            $('#editForm #room').val(data.room);
            $('#editForm #batchName').val(data.batchName);
            $('#editForm #timetableId').val(data.timetableId); // hidden field
        });
    });

    // Handle Edit Form submission
    $("#editForm").on("submit", function(e) {
        e.preventDefault();

        $.post('<%=request.getContextPath()%>/classSchedular', $(this).serialize(), function(response) {
            $('#editModal').modal('hide');
            refreshTimetableTable(); // refresh after update
        }).fail(function(xhr) {
            alert("Failed to update timetable: " + xhr.responseText);
        });
    });
    
    $(document).on("click", ".edit-batch", function () {
        const batchId = $(this).data("id");

        
        // Fetch batch data via AJAX
        $.get("<%=request.getContextPath()%>/get-batch-by-id?batchId=" + batchId, function(data) {
            // Assuming data = JSON with batchId, batchName, fromRoll, toRoll
            $("#editBatchId").val(data.batchId);
            $("#editBatchName").val(data.batchName);
            $("#editFromRoll").val(data.fromRoll);
            $("#editToRoll").val(data.toRoll);
            $("#editBatchModal").modal("show");
        }).fail(function(xhr) {
            alert("Failed to fetch batch: " + xhr.responseText);
        });
    });

    // Handle Form Submission
    $("#editBatchForm").submit(function (e) {
        e.preventDefault();

        const formData = $(this).serialize() + "&action=update-batch";

        $.post("<%=request.getContextPath()%>/classSchedular", formData, function (response) {
            if (response === "success") {
                $("#editBatchModal").modal("hide");
                refreshBatchTable(); // Update your table
            } else {
                alert("Update failed");
            }
        }).fail(function (xhr) {
            alert("Error: " + xhr.responseText);
        });
    });

    $.ajax({
        url: "<%=request.getContextPath()%>/classSchedular",
        method: "POST",
        data: { action: "get-subjects" }, // Pass additional filters if needed (like semester_id, class_id, etc.)
        success: function (response) {
            const $dropdown = $("#subjectDropdown");
            const $dropdown1 = $("#subjectDropdown1");
            $dropdown.empty(); // Clear old entries
            $dropdown1.empty(); // Clear old entries
            $dropdown.append(`<option value="">-- Select Subject --</option>`);
            $dropdown1.append(`<option value="">-- Select Subject --</option>`);

            response.forEach(subject => {
                $dropdown.append('<option value="'+ subject.subjectCode +'">'+ subject.subjectName + '</option>');
                $dropdown1.append('<option value="'+ subject.subjectCode +'">'+ subject.subjectName + '</option>');
            });
        },
        error: function (xhr) {
            alert("Error fetching subjects: " + xhr.responseText);
        }
    });

});
</script>

<%@ include file="/views/common/footer.jsp"%>
</body>
</html>
