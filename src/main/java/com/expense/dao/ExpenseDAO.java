package com.expense.dao;

import com.expense.model.Expense;
import com.expense.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the expenses table.
 * Every method opens+closes its own connection — keeps it simple,
 * avoids connection leaks, and is safe for stateless servlets.
 */
public class ExpenseDAO {

    // ── CREATE ─────────────────────────────────────────────────

    public boolean insert(Expense e) throws SQLException {
        String sql = "INSERT INTO expenses (title, amount, category_id, expense_date, description) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getTitle());
            ps.setBigDecimal(2, e.getAmount());
            ps.setInt(3, e.getCategoryId());
            ps.setDate(4, e.getExpenseDate());
            ps.setString(5, e.getDescription());

            return ps.executeUpdate() > 0;
        }
    }

    // ── READ — all with optional filters ──────────────────────

    /**
     * Flexible list query.
     * Pass null/empty to skip a filter.
     *
     * @param categoryId  0 = no filter
     * @param keyword     substring match on title/description
     * @param fromDate    ISO date string "YYYY-MM-DD" or null
     * @param toDate      ISO date string "YYYY-MM-DD" or null
     */
    public List<Expense> findAll(int categoryId, String keyword,
                                 String fromDate, String toDate) throws SQLException {

        StringBuilder sql = new StringBuilder(
            "SELECT e.id, e.title, e.amount, e.category_id, c.name AS category_name, " +
            "       e.expense_date, e.description, e.created_at, e.updated_at " +
            "FROM expenses e " +
            "JOIN categories c ON e.category_id = c.id " +
            "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (categoryId > 0) {
            sql.append("AND e.category_id = ? ");
            params.add(categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (e.title LIKE ? OR e.description LIKE ?) ");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (fromDate != null && !fromDate.isBlank()) {
            sql.append("AND e.expense_date >= ? ");
            params.add(fromDate);
        }
        if (toDate != null && !toDate.isBlank()) {
            sql.append("AND e.expense_date <= ? ");
            params.add(toDate);
        }

        sql.append("ORDER BY e.expense_date DESC, e.id DESC");

        List<Expense> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Convenience: get all expenses, no filters. */
    public List<Expense> findAll() throws SQLException {
        return findAll(0, null, null, null);
    }

    // ── READ — single by ID ────────────────────────────────────

    public Expense findById(int id) throws SQLException {
        String sql = "SELECT e.id, e.title, e.amount, e.category_id, c.name AS category_name, " +
                     "       e.expense_date, e.description, e.created_at, e.updated_at " +
                     "FROM expenses e " +
                     "JOIN categories c ON e.category_id = c.id " +
                     "WHERE e.id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    // ── UPDATE ─────────────────────────────────────────────────

    public boolean update(Expense e) throws SQLException {
        String sql = "UPDATE expenses SET title=?, amount=?, category_id=?, " +
                     "expense_date=?, description=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getTitle());
            ps.setBigDecimal(2, e.getAmount());
            ps.setInt(3, e.getCategoryId());
            ps.setDate(4, e.getExpenseDate());
            ps.setString(5, e.getDescription());
            ps.setInt(6, e.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ─────────────────────────────────────────────────

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM expenses WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── SUMMARY ────────────────────────────────────────────────

    /** Returns total spending grouped by category for the summary cards. */
    public List<Object[]> getCategorySummary() throws SQLException {
        String sql = "SELECT c.name, SUM(e.amount) AS total, COUNT(e.id) AS cnt " +
                     "FROM expenses e JOIN categories c ON e.category_id = c.id " +
                     "GROUP BY c.name ORDER BY total DESC";

        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("name"),
                    rs.getBigDecimal("total"),
                    rs.getInt("cnt")
                });
            }
        }
        return rows;
    }

    /** Grand total of all expenses. */
    public BigDecimal getTotalAmount() throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expenses";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        }
        return BigDecimal.ZERO;
    }

    // ── PRIVATE HELPERS ────────────────────────────────────────

    private Expense mapRow(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setId(rs.getInt("id"));
        e.setTitle(rs.getString("title"));
        e.setAmount(rs.getBigDecimal("amount"));
        e.setCategoryId(rs.getInt("category_id"));
        e.setCategoryName(rs.getString("category_name"));
        e.setExpenseDate(rs.getDate("expense_date"));
        e.setDescription(rs.getString("description"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        e.setUpdatedAt(rs.getTimestamp("updated_at"));
        return e;
    }
}
