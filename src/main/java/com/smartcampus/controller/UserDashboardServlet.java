package com.smartcampus.controller;

import com.smartcampus.model.Claim;
import com.smartcampus.model.DashboardStats;
import com.smartcampus.model.Item;
import com.smartcampus.model.MatchResult;
import com.smartcampus.model.User;
import com.smartcampus.service.ClaimService;
import com.smartcampus.service.ItemService;
import com.smartcampus.service.MatchingService;
import com.smartcampus.service.NotificationService;
import com.smartcampus.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Displays the personalized dashboard for logged-in students and college staff.
 */
@WebServlet("/user/dashboard")
public class UserDashboardServlet extends HttpServlet {

    private final ItemService itemService = new ItemService();
    private final ClaimService claimService = new ClaimService();
    private final MatchingService matchingService = new MatchingService();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession(false).getAttribute(Constants.SESSION_USER);

        DashboardStats stats = new DashboardStats();
        stats.setTotalLostReports(itemService.countUserItems(currentUser.getUserId(), Item.ItemType.LOST));
        stats.setTotalFoundReports(itemService.countUserItems(currentUser.getUserId(), Item.ItemType.FOUND));
        stats.setUnreadNotifications(notificationService.getUnreadCount(currentUser.getUserId()));

        List<Item> myReports = itemService.getUserReports(currentUser.getUserId(), null);
        List<Claim> myClaims = claimService.getUserClaims(currentUser.getUserId());
        List<MatchResult> potentialMatches = matchingService.findPotentialMatchesForUser(currentUser.getUserId());

        req.setAttribute("stats", stats);
        req.setAttribute("myReports", myReports);
        req.setAttribute("myClaims", myClaims);
        req.setAttribute("potentialMatches", potentialMatches);
        req.getRequestDispatcher("/WEB-INF/views/user/dashboard.jsp").forward(req, resp);
    }
}
