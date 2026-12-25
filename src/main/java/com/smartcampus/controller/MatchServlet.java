package com.smartcampus.controller;

import com.smartcampus.model.Item;
import com.smartcampus.model.MatchResult;
import com.smartcampus.model.User;
import com.smartcampus.service.ItemService;
import com.smartcampus.service.MatchingService;
import com.smartcampus.util.AppConfig;
import com.smartcampus.util.Constants;
import com.smartcampus.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Displays intelligent potential matches for the logged-in user's LOST reports
 * and lets users dismiss non-matching suggestions.
 */
@WebServlet(urlPatterns = {"/user/matches", "/user/matches/dismiss"})
public class MatchServlet extends HttpServlet {

    private final MatchingService matchingService = new MatchingService();
    private final ItemService itemService = new ItemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession(false).getAttribute(Constants.SESSION_USER);
        List<MatchResult> matches = matchingService.findPotentialMatchesForUser(currentUser.getUserId());
        req.setAttribute("matches", matches);
        req.setAttribute("threshold", AppConfig.getMatchingThreshold());
        req.getRequestDispatcher("/WEB-INF/views/user/matches.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer lostId = ValidationUtil.parsePositiveInt(req.getParameter("lostItemId"));
        Integer foundId = ValidationUtil.parsePositiveInt(req.getParameter("foundItemId"));
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);

        if (lostId != null && foundId != null) {
            Item lostItem = itemService.getItemById(lostId);
            if (lostItem != null && (lostItem.getUserId() == currentUser.getUserId() || currentUser.isAdmin())) {
                matchingService.dismissMatch(lostId, foundId);
                session.setAttribute(Constants.FLASH_SUCCESS, "Match suggestion dismissed.");
            }
        }
        resp.sendRedirect(req.getContextPath() + "/user/matches");
    }
}
