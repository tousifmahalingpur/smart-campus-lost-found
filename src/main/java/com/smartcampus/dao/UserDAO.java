package com.smartcampus.dao;

import com.smartcampus.exception.AppException;
import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.User;
import com.smartcampus.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the users table.
 */
public class UserDAO {

    private static final String ADMIN_CAPACITY_LOCK = "smart_campus_admin_capacity";

    public int createUser(User user) {
        try (Connection conn = DBConnection.getConnection()) {
            boolean adminLockAcquired = user.getRole() == User.Role.ADMIN;
            try {
                if (adminLockAcquired) {
                    acquireAdminCapacityLock(conn);
                    if (countAdmins(conn) >= 2) {
                        throw new ValidationException("The maximum of two administrator accounts has been reached.");
                    }
                }

                return insertUser(conn, user);
            } finally {
                if (adminLockAcquired) {
                    releaseAdminCapacityLock(conn);
                }
            }
        } catch (SQLException e) {
            throw new AppException("Error creating user account.", e);
        }
    }

    private int insertUser(Connection conn, User user) throws SQLException {
        String sql = "INSERT INTO users (name, email, phone, department, password_hash, role, account_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail().toLowerCase());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getDepartment());
            ps.setString(5, user.getPasswordHash());
            ps.setString(6, user.getRole().name());
            ps.setString(7, user.getAccountStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    user.setUserId(id);
                    return id;
                }
            }
            throw new SQLException("Failed to retrieve generated user ID.");
        }
    }

    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Error looking up user by email.", e);
        }
    }

    public User findById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Error looking up user by ID.", e);
        }
    }

    public List<User> findAll(String searchQuery, String roleFilter) {
        StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (searchQuery != null && !searchQuery.isBlank()) {
            sql.append(" AND (LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR phone LIKE ?)");
            String like = "%" + searchQuery.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (roleFilter != null && !roleFilter.isBlank()) {
            sql.append(" AND role = ?");
            params.add(roleFilter.trim().toUpperCase());
        }
        sql.append(" ORDER BY created_at DESC");

        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
            return users;
        } catch (SQLException e) {
            throw new AppException("Error retrieving users.", e);
        }
    }

    public List<User> findAllActiveAdmins() {
        String sql = "SELECT * FROM users WHERE role = 'ADMIN' AND account_status = 'ACTIVE'";
        List<User> admins = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                admins.add(mapRow(rs));
            }
            return admins;
        } catch (SQLException e) {
            throw new AppException("Error retrieving administrators.", e);
        }
    }

    public boolean hasAnyAdmin() {
        return countAdmins() > 0;
    }

    public int countAdmins() {
        try (Connection conn = DBConnection.getConnection()) {
            return countAdmins(conn);
        } catch (SQLException e) {
            throw new AppException("Error checking administrator existence.", e);
        }
    }

    private int countAdmins(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void updateProfile(int userId, String name, String phone, String department) {
        String sql = "UPDATE users SET name = ?, phone = ?, department = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, department);
            ps.setInt(4, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Error updating user profile.", e);
        }
    }

    public void updatePassword(int userId, String newPasswordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Error updating user password.", e);
        }
    }

    public void updateAccountStatus(int userId, User.AccountStatus status) {
        String sql = "UPDATE users SET account_status = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Error updating account status.", e);
        }
    }

    public void updateRole(int userId, User.Role role) {
        try (Connection conn = DBConnection.getConnection()) {
            boolean adminLockAcquired = role == User.Role.ADMIN;
            try {
                if (adminLockAcquired) {
                    acquireAdminCapacityLock(conn);
                    if (!isAdmin(conn, userId) && countAdmins(conn) >= 2) {
                        throw new ValidationException("The maximum of two administrator accounts has been reached.");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET role = ? WHERE user_id = ?")) {
                    ps.setString(1, role.name());
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }
            } finally {
                if (adminLockAcquired) {
                    releaseAdminCapacityLock(conn);
                }
            }
        } catch (SQLException e) {
            throw new AppException("Error updating user role.", e);
        }
    }

    private boolean isAdmin(Connection conn, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM users WHERE user_id = ? AND role = 'ADMIN'")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void acquireAdminCapacityLock(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT GET_LOCK(?, 10)")) {
            ps.setString(1, ADMIN_CAPACITY_LOCK);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) != 1) {
                    throw new AppException("Could not reserve an administrator slot. Please retry.");
                }
            }
        }
    }

    private void releaseAdminCapacityLock(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            ps.setString(1, ADMIN_CAPACITY_LOCK);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) != 1) {
                    throw new AppException("Could not release the administrator account lock.");
                }
            }
        }
    }

    public int countAllUsers() {
        return countQuery("SELECT COUNT(*) FROM users");
    }

    public int countActiveUsers() {
        return countQuery("SELECT COUNT(*) FROM users WHERE account_status = 'ACTIVE'");
    }

    private int countQuery(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new AppException("Error counting users.", e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setDepartment(rs.getString("department"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(User.Role.valueOf(rs.getString("role")));
        user.setAccountStatus(User.AccountStatus.valueOf(rs.getString("account_status")));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }
}
