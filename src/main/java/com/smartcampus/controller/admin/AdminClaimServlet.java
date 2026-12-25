package com.smartcampus.controller.admin;

import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.Claim;
import com.smartcampus.model.User;
import com.smartcampus.service.ClaimService;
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
 * Handles administrator listing, detailed inspection, approval, and rejection of ownership claims.
 */
@WebServlet(urlPatterns = {"/admin/claims", "/admin/claim-review"})
public class AdminClaimServlet extends HttpServlet {

    private final ClaimService claimService = new ClaimService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/admin/claim-review".equals(path)) {
            Integer claimId = ValidationUtil.parsePositiveInt(req.getParameter("id"));
            if (claimId == null) {
                resp.sendRedirect(req.getContextPath() + "/admin/claims");
                return;
            }
            Claim claim = claimService.getClaimById(claimId);
            if (claim == null) {
                req.getSession(false).setAttribute(Constants.FLASH_ERROR, "Claim not found.");
                resp.sendRedirect(req.getContextPath() + "/admin/claims");
                return;
            }
            req.setAttribute("claim", claim);
            req.getRequestDispatcher("/WEB-INF/views/admin/review-claim.jsp").forward(req, resp);
            return;
        }

        String statusFilter = ValidationUtil.trimToNull(req.getParameter("status"));
        List<Claim> claims = claimService.getAllClaims(statusFilter);
        req.setAttribute("claims", claims);
        req.setAttribute("statusFilter", statusFilter);
        req.getRequestDispatcher("/WEB-INF/views/admin/manage-claims.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User admin = (User) session.getAttribute(Constants.SESSION_USER);

        Integer claimId = ValidationUtil.parsePositiveInt(req.getParameter("claimId"));
        String decision = ValidationUtil.trimToNull(req.getParameter("decision"));
        String remarks = req.getParameter("adminRemarks");

        try {
            if (claimId == null || decision == null) {
                throw new ValidationException("Invalid claim review submission.");
            }
            if ("APPROVE".equalsIgnoreCase(decision)) {
                claimService.approveClaim(admin, claimId, remarks);
                session.setAttribute(Constants.FLASH_SUCCESS,
                        "Claim approved! Item status moved to CLAIM_APPROVED (awaiting physical handover).");
            } else if ("REJECT".equalsIgnoreCase(decision)) {
                claimService.rejectClaim(admin, claimId, remarks);
                session.setAttribute(Constants.FLASH_SUCCESS, "Claim rejected and claimant notified.");
            } else {
                throw new ValidationException("Unsupported claim decision.");
            }
        } catch (ValidationException e) {
            session.setAttribute(Constants.FLASH_ERROR, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/admin/claim-review?id=" + claimId);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/admin/claims");
    }
}
