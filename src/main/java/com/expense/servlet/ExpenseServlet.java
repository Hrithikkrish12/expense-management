package com.expense.servlet;

import com.expense.dao.CategoryDAO;
import com.expense.dao.ExpenseDAO;
import com.expense.model.Category;
import com.expense.model.Expense;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * Single front-controller servlet.
 * URL pattern: /expenses
 *
 * Actions dispatched via ?action= parameter:
 *   list   (GET)  → show all expenses with filters
 *   new    (GET)  → show add form
 *   create (POST) → insert expense, redirect to list
 *   edit   (GET)  → show edit form
 *   update (POST) → update expense, redirect to list
 *   delete (POST) → delete expense, redirect to list
 */
@WebServlet("/expenses")
public class ExpenseServlet extends HttpServlet {

    private final ExpenseDAO  expenseDAO  = new ExpenseDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    // ── GET dispatcher ─────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            switch (action) {
                case "new"  -> showAddForm(req, res);
                case "edit" -> showEditForm(req, res);
                default     -> listExpenses(req, res);
            }
        } catch (SQLException ex) {
            throw new ServletException("Database error: " + ex.getMessage(), ex);
        }
    }

    // ── POST dispatcher ────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            switch (action) {
                case "create" -> createExpense(req, res);
                case "update" -> updateExpense(req, res);
                case "delete" -> deleteExpense(req, res);
                default       -> res.sendRedirect(req.getContextPath() + "/expenses");
            }
        } catch (SQLException ex) {
            throw new ServletException("Database error: " + ex.getMessage(), ex);
        }
    }

    // ── LIST ───────────────────────────────────────────────────

    private void listExpenses(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {

        // Read optional filter params
        String categoryParam = req.getParameter("categoryId");
        int categoryId = (categoryParam != null && !categoryParam.isBlank())
                         ? Integer.parseInt(categoryParam) : 0;
        String keyword  = req.getParameter("keyword");
        String fromDate = req.getParameter("fromDate");
        String toDate   = req.getParameter("toDate");

        List<Expense>  expenses   = expenseDAO.findAll(categoryId, keyword, fromDate, toDate);
        List<Category> categories = categoryDAO.findAll();
        BigDecimal     total      = expenseDAO.getTotalAmount();

        req.setAttribute("expenses",   expenses);
        req.setAttribute("categories", categories);
        req.setAttribute("total",      total);

        // Pass filter values back for form persistence
        req.setAttribute("filterCategoryId", categoryId);
        req.setAttribute("filterKeyword",    keyword != null ? keyword : "");
        req.setAttribute("filterFromDate",   fromDate != null ? fromDate : "");
        req.setAttribute("filterToDate",     toDate   != null ? toDate   : "");

        req.getRequestDispatcher("/WEB-INF/list.jsp").forward(req, res);
    }

    // ── ADD FORM ───────────────────────────────────────────────

    private void showAddForm(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {

        req.setAttribute("categories", categoryDAO.findAll());
        req.setAttribute("expense", new Expense()); // empty bean
        req.getRequestDispatcher("/WEB-INF/form.jsp").forward(req, res);
    }

    // ── CREATE ─────────────────────────────────────────────────

    private void createExpense(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, IOException {

        Expense e = buildExpenseFromRequest(req);
        expenseDAO.insert(e);
        res.sendRedirect(req.getContextPath() + "/expenses?flash=created");
    }

    // ── EDIT FORM ──────────────────────────────────────────────

    private void showEditForm(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {

        int id = Integer.parseInt(req.getParameter("id"));
        Expense expense = expenseDAO.findById(id);

        if (expense == null) {
            res.sendRedirect(req.getContextPath() + "/expenses?flash=notfound");
            return;
        }

        req.setAttribute("expense",    expense);
        req.setAttribute("categories", categoryDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/form.jsp").forward(req, res);
    }

    // ── UPDATE ─────────────────────────────────────────────────

    private void updateExpense(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, IOException {

        Expense e = buildExpenseFromRequest(req);
        e.setId(Integer.parseInt(req.getParameter("id")));
        expenseDAO.update(e);
        res.sendRedirect(req.getContextPath() + "/expenses?flash=updated");
    }

    // ── DELETE ─────────────────────────────────────────────────

    private void deleteExpense(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, IOException {

        int id = Integer.parseInt(req.getParameter("id"));
        expenseDAO.delete(id);
        res.sendRedirect(req.getContextPath() + "/expenses?flash=deleted");
    }

    // ── HELPER: build Expense from form params ─────────────────

    private Expense buildExpenseFromRequest(HttpServletRequest req) {
        Expense e = new Expense();
        e.setTitle(req.getParameter("title").trim());
        e.setAmount(new BigDecimal(req.getParameter("amount")));
        e.setCategoryId(Integer.parseInt(req.getParameter("categoryId")));
        e.setExpenseDate(Date.valueOf(req.getParameter("expenseDate")));
        String desc = req.getParameter("description");
        e.setDescription(desc != null ? desc.trim() : "");
        return e;
    }
}
