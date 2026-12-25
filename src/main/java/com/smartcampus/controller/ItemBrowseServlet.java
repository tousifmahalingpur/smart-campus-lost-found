package com.smartcampus.controller;

import com.smartcampus.model.Item;
import com.smartcampus.model.ItemStatusHistory;
import com.smartcampus.model.User;
import com.smartcampus.service.AdminService;
import com.smartcampus.service.ItemService;
import com.smartcampus.util.Constants;
import com.smartcampus.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Date;
import java.util.List;

/**
 * Handles browsing all reported items, advanced search & filtering, and viewing item details.
 */
@WebServlet(urlPatterns = {"/items", "/search", "/item-details"})
public class ItemBrowseServlet extends HttpServlet {

    private final ItemService itemService = new ItemService();
    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        HttpSession session = req.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute(Constants.SESSION_USER) : null;
        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        if ("/item-details".equals(path)) {
            Integer itemId = ValidationUtil.parsePositiveInt(req.getParameter("id"));
            if (itemId == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Invalid item ID.");
                return;
            }
            Item item = itemService.getItemById(itemId);
            if (item == null || (item.getStatus() == Item.ItemStatus.REJECTED && !isAdmin
                    && (currentUser == null || currentUser.getUserId() != item.getUserId()))) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Item not found.");
                return;
            }

            boolean canViewPrivate = isAdmin || (currentUser != null && currentUser.getUserId() == item.getUserId());
            List<ItemStatusHistory> history = adminService.getItemHistory(itemId);

            req.setAttribute("item", item);
            req.setAttribute("canViewPrivate", canViewPrivate);
            req.setAttribute("history", history);
            req.getRequestDispatcher("/WEB-INF/views/user/item-details.jsp").forward(req, resp);
            return;
        }

        // /items or /search
        String keyword = ValidationUtil.trimToNull(req.getParameter("keyword"));
        String category = ValidationUtil.trimToNull(req.getParameter("category"));
        String itemType = ValidationUtil.trimToNull(req.getParameter("itemType"));
        String location = ValidationUtil.trimToNull(req.getParameter("location"));
        String status = ValidationUtil.trimToNull(req.getParameter("status"));
        Date fromDate = ValidationUtil.parseSqlDate(req.getParameter("fromDate"));
        Date toDate = ValidationUtil.parseSqlDate(req.getParameter("toDate"));

        List<Item> results = itemService.searchItems(
                keyword, category, itemType, location, fromDate, toDate, status, isAdmin
        );

        req.setAttribute("items", results);
        req.setAttribute("categories", Constants.ITEM_CATEGORIES);
        req.setAttribute("locations", Constants.SUGGESTED_LOCATIONS);
        req.setAttribute("keyword", keyword);
        req.setAttribute("category", category);
        req.setAttribute("itemType", itemType);
        req.setAttribute("location", location);
        req.setAttribute("status", status);
        req.setAttribute("fromDate", req.getParameter("fromDate"));
        req.setAttribute("toDate", req.getParameter("toDate"));

        if ("/search".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/user/search.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/WEB-INF/views/user/browse-items.jsp").forward(req, resp);
        }
    }
}
