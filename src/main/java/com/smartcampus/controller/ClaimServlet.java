package com.smartcampus.controller;

import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.Claim;
import com.smartcampus.model.Item;
import com.smartcampus.model.User;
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
 * Handles submitting ownership claims on FOUND items and tracking user claims.
 */
@WebServlet(urlPatterns = {"/user/claim", "/user/my-claims"})
public class ClaimServlet extends HttpServlet {

    private final ClaimService claimService = new ClaimService();
    private final ItemService itemService = new ItemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        String path = req.getServletPath();

        if ("/user/my-claims".equals(path)) {
            List<Claim> claims = claimService.getUserClaims(currentUser.getUserId());
            req.setAttribute("claims", claims);
            req.getRequestDispatcher("/WEB-INF/views/user/my-claims.jsp").forward(req, resp);
            return;
        }

        Integer itemId = ValidationUtil.parsePositiveInt(req.getParameter("itemId"));
        if (itemId == null) {
            session.setAttribute(Constants.FLASH_ERROR, "Please select a found item to claim.");
            resp.sendRedirect(req.getContextPath() + "/items?itemType=FOUND");
            return;
        }

        Item item = itemService.getItemById(itemId);
        if (item == null || item.getItemType() != Item.ItemType.FOUND || item.getStatus() != Item.ItemStatus.OPEN) {
            session.setAttribute(Constants.FLASH_ERROR, "This item is not available for ownership claims.");
            resp.sendRedirect(req.getContextPath() + "/items?itemType=FOUND");
            return;
        }

        if (item.getUserId() == currentUser.getUserId()) {
            session.setAttribute(Constants.FLASH_ERROR, "You cannot claim an item that you reported as found.");
            resp.sendRedirect(req.getContextPath() + "/item-details?id=" + itemId);
            return;
        }

        req.setAttribute("item", item);
        req.setAttribute("locations", Constants.SUGGESTED_LOCATIONS);
        req.getRequestDispatcher("/WEB-INF/views/user/submit-claim.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);

        Integer itemId = ValidationUtil.parsePositiveInt(req.getParameter("itemId"));
        if (itemId == null) {
            session.setAttribute(Constants.FLASH_ERROR, "Invalid item selected.");
            resp.sendRedirect(req.getContextPath() + "/items?itemType=FOUND");
            return;
        }

        String claimDetails = req.getParameter("claimDetails");
        String lostDate = req.getParameter("lostDate");
        String lostLocation = req.getParameter("lostLocation");
        String identifyingCharacteristics = req.getParameter("identifyingCharacteristics");
        String ownershipEvidence = req.getParameter("ownershipEvidence");

        try {
            claimService.submitClaim(
                    currentUser, itemId, claimDetails, lostDate, lostLocation,
                    identifyingCharacteristics, ownershipEvidence
            );
            session.setAttribute(Constants.FLASH_SUCCESS,
                    "Your ownership claim has been submitted and is pending administrator verification.");
            resp.sendRedirect(req.getContextPath() + "/user/my-claims");
        } catch (ValidationException e) {
            Item item = itemService.getItemById(itemId);
            if (item == null) {
                session.setAttribute(Constants.FLASH_ERROR, e.getMessage());
                resp.sendRedirect(req.getContextPath() + "/items?itemType=FOUND");
                return;
            }
            req.setAttribute("error", e.getMessage());
            req.setAttribute("item", item);
            req.setAttribute("locations", Constants.SUGGESTED_LOCATIONS);
            req.setAttribute("claimDetails", claimDetails);
            req.setAttribute("lostDate", lostDate);
            req.setAttribute("lostLocation", lostLocation);
            req.setAttribute("identifyingCharacteristics", identifyingCharacteristics);
            req.setAttribute("ownershipEvidence", ownershipEvidence);
            req.getRequestDispatcher("/WEB-INF/views/user/submit-claim.jsp").forward(req, resp);
        }
    }
}
