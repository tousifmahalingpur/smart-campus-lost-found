package com.smartcampus.controller;

import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.Item;
import com.smartcampus.model.User;
import com.smartcampus.service.ItemService;
import com.smartcampus.util.Constants;
import com.smartcampus.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.util.List;

/**
 * Handles Lost Item Reporting, Found Item Reporting (with optional image upload),
 * and viewing the user's own submitted reports.
 */
@WebServlet(urlPatterns = {"/user/report-lost", "/user/report-found", "/user/my-reports"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class ItemReportServlet extends HttpServlet {

    private final ItemService itemService = new ItemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        User currentUser = (User) req.getSession(false).getAttribute(Constants.SESSION_USER);

        req.setAttribute("categories", Constants.ITEM_CATEGORIES);
        req.setAttribute("locations", Constants.SUGGESTED_LOCATIONS);

        switch (path) {
            case "/user/report-lost" ->
                    req.getRequestDispatcher("/WEB-INF/views/user/report-lost.jsp").forward(req, resp);
            case "/user/report-found" ->
                    req.getRequestDispatcher("/WEB-INF/views/user/report-found.jsp").forward(req, resp);
            case "/user/my-reports" -> {
                String typeParam = ValidationUtil.trimToNull(req.getParameter("type"));
                Item.ItemType filter = null;
                if ("LOST".equalsIgnoreCase(typeParam)) {
                    filter = Item.ItemType.LOST;
                } else if ("FOUND".equalsIgnoreCase(typeParam)) {
                    filter = Item.ItemType.FOUND;
                }
                List<Item> reports = itemService.getUserReports(currentUser.getUserId(), filter);
                req.setAttribute("reports", reports);
                req.setAttribute("typeFilter", typeParam);
                req.getRequestDispatcher("/WEB-INF/views/user/my-reports.jsp").forward(req, resp);
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!ValidationUtil.isValidCsrfToken(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or expired security token.");
            return;
        }

        String path = req.getServletPath();
        Item.ItemType itemType;
        String jspView;
        if ("/user/report-lost".equals(path)) {
            itemType = Item.ItemType.LOST;
            jspView = "/WEB-INF/views/user/report-lost.jsp";
        } else if ("/user/report-found".equals(path)) {
            itemType = Item.ItemType.FOUND;
            jspView = "/WEB-INF/views/user/report-found.jsp";
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);

        String itemName = req.getParameter("itemName");
        String category = req.getParameter("category");
        String description = req.getParameter("description");
        String privateNotes = req.getParameter("privateNotes");
        String location = req.getParameter("location");
        String itemDate = req.getParameter("itemDate");
        String additionalInfo = req.getParameter("additionalInfo");
        boolean hideImageFromPublic = "on".equalsIgnoreCase(req.getParameter("hideImageFromPublic"))
                || "true".equalsIgnoreCase(req.getParameter("hideImageFromPublic"));

        try {
            Part imagePart = req.getPart("image");
            Item saved = itemService.reportItem(
                    currentUser, itemType, itemName, category, description,
                    privateNotes, location, itemDate, additionalInfo, hideImageFromPublic, imagePart
            );

            session.setAttribute(Constants.FLASH_SUCCESS,
                    itemType.name() + " report submitted successfully! Reference ID: " + saved.getItemCode());
            resp.sendRedirect(req.getContextPath() + "/user/my-reports");
        } catch (ValidationException | IllegalStateException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("categories", Constants.ITEM_CATEGORIES);
            req.setAttribute("locations", Constants.SUGGESTED_LOCATIONS);
            req.setAttribute("itemName", itemName);
            req.setAttribute("category", category);
            req.setAttribute("description", description);
            req.setAttribute("privateNotes", privateNotes);
            req.setAttribute("location", location);
            req.setAttribute("itemDate", itemDate);
            req.setAttribute("additionalInfo", additionalInfo);
            req.setAttribute("hideImageFromPublic", hideImageFromPublic);
            req.getRequestDispatcher(jspView).forward(req, resp);
        }
    }
}
