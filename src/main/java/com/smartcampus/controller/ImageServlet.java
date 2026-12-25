package com.smartcampus.controller;

import com.smartcampus.dao.ItemDAO;
import com.smartcampus.model.Item;
import com.smartcampus.model.User;
import com.smartcampus.util.AppConfig;
import com.smartcampus.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Securely streams uploaded item images while preventing directory traversal
 * and respecting the hide_image_from_public privacy setting for found items.
 */
@WebServlet("/uploads/*")
public class ImageServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Only allow single-segment safe filenames (UUID + extension)
        String fileName = pathInfo.substring(1);
        if (fileName.contains("/") || fileName.contains("\\") || fileName.contains("..")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Item item = itemDAO.findByImagePath(fileName);
        if (item != null && item.isHideImageFromPublic()) {
            HttpSession session = req.getSession(false);
            User user = session != null ? (User) session.getAttribute(Constants.SESSION_USER) : null;
            boolean allowed = user != null && (user.isAdmin() || user.getUserId() == item.getUserId());
            if (!allowed) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "This image is restricted for ownership verification.");
                return;
            }
        }

        Path uploadDir = AppConfig.getUploadDirectory();
        Path filePath = uploadDir.resolve(fileName).normalize();
        if (!filePath.startsWith(uploadDir) || !Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = getServletContext().getMimeType(fileName);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }
        resp.setContentType(contentType);
        resp.setContentLengthLong(Files.size(filePath));
        Files.copy(filePath, resp.getOutputStream());
    }
}
