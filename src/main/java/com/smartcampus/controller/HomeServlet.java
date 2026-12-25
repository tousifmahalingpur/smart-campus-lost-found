package com.smartcampus.controller;

import com.smartcampus.dao.ItemDAO;
import com.smartcampus.model.DashboardStats;
import com.smartcampus.model.Item;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Serves the public Home and About Project pages with live database statistics.
 */
@WebServlet(urlPatterns = {"/home", "/about"})
public class HomeServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/about".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/common/about.jsp").forward(req, resp);
            return;
        }

        DashboardStats stats = new DashboardStats();
        stats.setTotalLostReports(itemDAO.countByType(Item.ItemType.LOST));
        stats.setTotalFoundReports(itemDAO.countByType(Item.ItemType.FOUND));
        stats.setOpenReports(itemDAO.countByStatus(Item.ItemStatus.OPEN));
        stats.setRecoveredItems(itemDAO.countByStatus(Item.ItemStatus.RECOVERED));

        List<Item> recentItems = itemDAO.findRecentPublicItems(6);
        req.setAttribute("stats", stats);
        req.setAttribute("recentItems", recentItems);
        req.getRequestDispatcher("/WEB-INF/views/common/home.jsp").forward(req, resp);
    }
}
