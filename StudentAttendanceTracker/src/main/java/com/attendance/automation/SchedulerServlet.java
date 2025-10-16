package com.attendance.automation;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

@WebServlet(urlPatterns = "/AutoAttendanceScheduler", loadOnStartup = 1)
public class SchedulerServlet extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ScheduledExecutorService scheduler;

    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("Initializing Auto Attendance Scheduler...");

        scheduler = Executors.newSingleThreadScheduledExecutor();

        AutoAttendanceMarker marker = new AutoAttendanceMarker();

        // Runs every hour with no initial delay
        scheduler.scheduleAtFixedRate(marker::run, 0, 1, TimeUnit.HOURS);

        System.out.println("Auto Attendance Scheduler started.");
    }

    @Override
    public void destroy() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
            System.out.println("Auto Attendance Scheduler stopped.");
        }
        super.destroy();
    }
}
