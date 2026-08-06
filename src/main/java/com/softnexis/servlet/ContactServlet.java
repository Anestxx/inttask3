package com.softnexis.servlet;

import com.softnexis.dao.ContactDAO;
import com.softnexis.dao.ContactDAOImpl;
import com.softnexis.model.Contact;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebServlet;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/contacts")
public class ContactServlet extends HttpServlet {
    private ContactDAO contactDAO;

    @Override
    public void init() throws ServletException {
        contactDAO = new ContactDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String search = req.getParameter("search");
        try {
            List<Contact> contacts = (search != null && !search.trim().isEmpty())
                    ? contactDAO.searchContacts(search.trim())
                    : contactDAO.getAllContacts();
            req.setAttribute("contacts", contacts);
            req.getRequestDispatcher("/WEB-INF/jsp/contact-list.jsp").forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace(System.err);
            req.setAttribute("error", "Service temporarily unavailable: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/error.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");

        Map<String, String> errors = new HashMap<>();
        if (name == null || name.trim().isEmpty()) errors.put("name", "Name is required");
        if (email == null || email.trim().isEmpty()) errors.put("email", "Email is required");

        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            doGet(req, resp);
            return;
        }

        Contact c = new Contact(name.trim(), email.trim(), (phone != null) ? phone.trim() : null);
        try {
            contactDAO.addContact(c);
            resp.sendRedirect(req.getContextPath() + "/contacts");
        } catch (SQLException e) {
            e.printStackTrace(System.err);
            String sqlState = e.getSQLState();
            if ("23505".equals(sqlState)) { // unique violation in Postgres/H2
                errors.put("email", "Email already exists");
                req.setAttribute("errors", errors);
                doGet(req, resp);
            } else {
                req.setAttribute("error", "Unable to save contact: " + e.getMessage());
                req.getRequestDispatcher("/WEB-INF/jsp/error.jsp").forward(req, resp);
            }
        }
    }
}
