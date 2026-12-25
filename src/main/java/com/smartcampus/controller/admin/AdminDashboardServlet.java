package com.smartcampus.controller.admin;

import com.smartcampus.model.Claim;
import com.smartcampus.model.DashboardStats;
import com.smartcampus.model.ItemStatusHistory;
import com.smartcampus.service.AdminService;
import com.smartcampus.service.ClaimService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Displays the Administrator Dashboard with system-wide statistics and recent activity.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();
    private final ClaimService claimService = new ClaimService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        DashboardStats stats = adminService.getDashboardStats();
        List<Claim> pendingClaims = claimService.getAllClaims("PENDING");
        List<ItemStatusHistory> recentActivity = adminService.getRecentActivity(10);

        req.setAttribute("stats", stats);
        req.setAttribute("pendingClaims", pendingClaims);
        req.setAttribute("recentActivity", recentActivity);
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
