package com.smartcampus.controller.admin;

import com.smartcampus.exception.AppException;
import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.Item;
import com.smartcampus.model.User;
import com.smartcampus.service.AdminService;
import com.smartcampus.service.ClaimService;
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
import java.util.List;

/**
 * Handles administrator management of Lost reports, Found reports, All items, and Recovery workflow.
 */
@WebServlet(urlPatterns = {"/admin/items", "/admin/lost-reports", "/admin/found-reports", "/admin/recovery"})
public class AdminItemServlet extends HttpServlet {

    private final ItemService itemService = new ItemService();
    private final AdminService adminService = new AdminService();
    private final ClaimService claimService = new ClaimService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String keyword = ValidationUtil.trimToNull(req.getParameter("keyword"));
        String category = ValidationUtil.trimToNull(req.getParameter("category"));
        String status = ValidationUtil.trimToNull(req.getParameter("status"));

        req.setAttribute("categories", Constants.ITEM_CATEGORIES);
        req.setAttribute("keyword", keyword);
        req.setAttribute("category", category);
        req.setAttribute("status", status);

        switch (path) {
            case "/admin/lost-reports" -> {
                List<Item> items = itemService.searchItems(keyword, category, "LOST", null, null, null, status, true);
                req.setAttribute("items", items);
                req.getRequestDispatcher("/WEB-INF/views/admin/manage-lost.jsp").forward(req, resp);
            }
            case "/admin/found-reports" -> {
                List<Item> items = itemService.searchItems(keyword, category, "FOUND", null, null, null, status, true);
                req.setAttribute("items", items);
                req.getRequestDispatcher("/WEB-INF/views/admin/manage-found.jsp").forward(req, resp);
            }
            case "/admin/recovery" -> {
                List<Item> handoverItems = itemService.searchItems(
                        keyword, category, null, null, null, null, "CLAIM_APPROVED", true);
                List<Item> recoveredItems = itemService.searchItems(
                        keyword, category, null, null, null, null, "RECOVERED", true);
                req.setAttribute("handoverItems", handoverItems);
                req.setAttribute("recoveredItems", recoveredItems);
                req.getRequestDispatcher("/WEB-INF/views/admin/recovery.jsp").forward(req, resp);
            }
            default -> {
                String type = ValidationUtil.trimToNull(req.getParameter("itemType"));
                List<Item> items = itemService.searchItems(keyword, category, type, null, null, null, status, true);
                req.setAttribute("items", items);
                req.setAttribute("itemType", type);
                req.getRequestDispatcher("/WEB-INF/views/admin/manage-items.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User admin = (User) session.getAttribute(Constants.SESSION_USER);
        String path = req.getServletPath();
        String action = ValidationUtil.trimToNull(req.getParameter("action"));
        Integer itemId = ValidationUtil.parsePositiveInt(req.getParameter("itemId"));
        String remarks = req.getParameter("remarks");
        String redirectTarget = ValidationUtil.trimToNull(req.getParameter("returnTo"));
        if (redirectTarget == null || !redirectTarget.startsWith("/admin/")) {
            redirectTarget = path;
        }

        try {
            if (itemId == null) {
                throw new ValidationException("Invalid item ID.");
            }
            if ("recover".equalsIgnoreCase(action)) {
                claimService.markItemRecovered(admin, itemId, remarks);
                session.setAttribute(Constants.FLASH_SUCCESS, "Item marked as RECOVERED and logged in audit history.");
            } else if ("delete-recovered".equalsIgnoreCase(action)) {
                adminService.deleteRecoveredItem(admin, itemId);
                session.setAttribute(Constants.FLASH_SUCCESS, "Recovered item and its related records were deleted.");
            } else if ("privacy".equalsIgnoreCase(action)) {
                String privateNotes = req.getParameter("privateNotes");
                boolean hideImg = "on".equalsIgnoreCase(req.getParameter("hideImageFromPublic"))
                        || "true".equalsIgnoreCase(req.getParameter("hideImageFromPublic"));
                adminService.updateItemPrivacy(admin, itemId, privateNotes, hideImg);
                session.setAttribute(Constants.FLASH_SUCCESS, "Item privacy & verification notes updated.");
            } else {
                String statusStr = ValidationUtil.trimToNull(req.getParameter("newStatus"));
                if (statusStr == null) {
                    throw new ValidationException("Target status is required.");
                }
                Item.ItemStatus newStatus = Item.ItemStatus.valueOf(statusStr.toUpperCase());
                adminService.updateItemStatus(admin, itemId, newStatus, remarks);
                session.setAttribute(Constants.FLASH_SUCCESS, "Item status updated to " + newStatus.name() + ".");
            }
        } catch (IllegalArgumentException | ValidationException e) {
            session.setAttribute(Constants.FLASH_ERROR, e.getMessage());
        } catch (AppException e) {
            session.setAttribute(Constants.FLASH_ERROR, e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + redirectTarget);
    }
}
