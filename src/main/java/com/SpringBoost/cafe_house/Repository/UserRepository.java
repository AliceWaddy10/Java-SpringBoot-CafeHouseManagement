package com.SpringBoost.cafe_house.Repository;


import java.sql.Timestamp;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.SpringBoost.cafe_house.Model.UserBean;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // --- Save user with auto-generated staff ID ---
    public int save(UserBean user) {
        // --- Generate staff ID ---
        // Use "STF" prefix for ALL users regardless of role
        String prefix = "STF";
        
        // Get the last staff ID for ANY role to maintain sequence
        String lastStaffIdSql = "SELECT staff_id FROM user WHERE staff_id LIKE 'STF%' ORDER BY id DESC LIMIT 1";
        List<String> lastStaff = jdbcTemplate.query(lastStaffIdSql, 
                (rs, rowNum) -> rs.getString("staff_id"));
        String newStaffId;
        if (lastStaff.isEmpty()) {
            newStaffId = prefix + "001";
        } else {
            String lastId = lastStaff.get(0).substring(3); // remove STF
            int nextId = Integer.parseInt(lastId) + 1;
            newStaffId = String.format("%s%03d", prefix, nextId);
        }
        user.setStaffId(newStaffId);

        // --- Insert user ---
        String sql = "INSERT INTO user (name, email, password, created_at, is_delete, role, gender, staff_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                user.getName(),
                user.getEmail(),
                user.getPassword(),
                new Timestamp(user.getCreatedAt().getTime()),
                user.getIsDelete(),
                user.getRole(),
                user.getGender(),
                user.getStaffId()
        );
    }

    // --- Login ---
    public UserBean login(String email, String password) {
        String sql = "SELECT * FROM user WHERE email = ? AND password = ?";
        List<UserBean> users = jdbcTemplate.query(sql, new Object[]{email, password}, (rs, rowNum) -> {
            UserBean u = new UserBean();
            u.setId(rs.getInt("id"));
            u.setName(rs.getString("name"));
            u.setEmail(rs.getString("email"));
            u.setPassword(rs.getString("password"));
            u.setRole(rs.getInt("role"));
            u.setGender(rs.getString("gender"));
            u.setStaffId(rs.getString("staff_id"));
            u.setCreatedAt(rs.getTimestamp("created_at"));
            u.setIsDelete(rs.getInt("is_delete"));
            u.setOtpCode(rs.getString("otp_code"));
            u.setOtpExpiry(rs.getTimestamp("otp_expiry"));
            return u;
        });
        return users.isEmpty() ? null : users.get(0);
    }

    // --- Count users by role ---
    public int countUsersByRole(int roleId) {
        String sql = "SELECT COUNT(*) FROM user WHERE role = ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{roleId}, Integer.class);
    }

    // --- Total users ---
    public int getTotalUsers() {
        String sql = "SELECT COUNT(*) FROM user";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // --- Active users ---
    public int getActiveUsers() {
        String sql = "SELECT COUNT(*) FROM user WHERE is_delete = 0";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
	
    // Find user by email
    public UserBean findByEmail(String email) {
        String sql = "SELECT * FROM user WHERE email = ? AND is_delete = 0";
        try {
            return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                UserBean u = new UserBean();
                u.setId(rs.getInt("id"));
                u.setName(rs.getString("name"));
                u.setEmail(rs.getString("email"));
                u.setPassword(rs.getString("password"));
                u.setRole(rs.getInt("role"));
                u.setGender(rs.getString("gender"));
                u.setStaffId(rs.getString("staff_id"));
                u.setCreatedAt(rs.getTimestamp("created_at"));
                u.setIsDelete(rs.getInt("is_delete"));
                u.setOtpCode(rs.getString("otp_code"));
                u.setOtpExpiry(rs.getTimestamp("otp_expiry"));
                return u;
            }, email);
        } catch (Exception e) {
            return null;
        }
    }
	
    // Update password
    public int updatePassword(String email, String newPassword) {
        String sql = "UPDATE user SET password = ? WHERE email = ? AND is_delete = 0";
        return jdbcTemplate.update(sql, newPassword, email);
    }

    // --- Find all users ---
    public List<UserBean> findAll() {
        String sql = "SELECT * FROM user WHERE is_delete = 0";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            UserBean u = new UserBean();
            u.setId(rs.getInt("id"));
            u.setName(rs.getString("name"));
            u.setEmail(rs.getString("email"));
            u.setPassword(rs.getString("password"));
            u.setRole(rs.getInt("role"));
            u.setGender(rs.getString("gender"));
            u.setStaffId(rs.getString("staff_id"));
            u.setCreatedAt(rs.getTimestamp("created_at"));
            u.setIsDelete(rs.getInt("is_delete"));
            u.setOtpCode(rs.getString("otp_code"));
            u.setOtpExpiry(rs.getTimestamp("otp_expiry"));
            return u;
        });
    }

    // --- Find by ID ---
    public UserBean findById(int id) {
        String sql = "SELECT * FROM user WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            UserBean u = new UserBean();
            u.setId(rs.getInt("id"));
            u.setName(rs.getString("name"));
            u.setEmail(rs.getString("email"));
            u.setPassword(rs.getString("password"));
            u.setRole(rs.getInt("role"));
            u.setGender(rs.getString("gender"));
            u.setStaffId(rs.getString("staff_id"));
            u.setCreatedAt(rs.getTimestamp("created_at"));
            u.setIsDelete(rs.getInt("is_delete"));
            u.setOtpCode(rs.getString("otp_code"));
            u.setOtpExpiry(rs.getTimestamp("otp_expiry"));
            return u;
        }, id);
    }
 // In UserRepository - make sure this method updates ALL fields including role
    public int update(UserBean user) {
        System.out.println("📝 DATABASE UPDATE - Updating user ID: " + user.getId());
        System.out.println("Name: " + user.getName());
        System.out.println("Email: " + user.getEmail()); 
        System.out.println("Role: " + user.getRole());
        System.out.println("Gender: " + user.getGender());
        System.out.println("Password: " + (user.getPassword() != null ? "***" : "null"));
        
        String sql = "UPDATE user SET name=?, email=?, gender=?, role=?, password=? WHERE id=?";
        
        try {
            int result = jdbcTemplate.update(sql,
                    user.getName(),
                    user.getEmail(), 
                    user.getGender(),
                    user.getRole(), // ✅ Make sure role is included
                    user.getPassword(),
                    user.getId());
            
            System.out.println("✅ DATABASE UPDATE SUCCESS - Rows updated: " + result);
            return result;
            
        } catch (Exception e) {
            System.out.println("❌ DATABASE UPDATE FAILED: " + e.getMessage());
            throw e;
        }
    }
    // --- Delete user (soft delete) ---
    public int delete(int id) {
        String sql = "UPDATE user SET is_delete = 1 WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
    
    // --- Get deleted users ---
    public List<UserBean> getDeletedUsers() {
        String sql = "SELECT * FROM user WHERE is_delete = TRUE ";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(UserBean.class));
    }

    // --- Restore a deleted user ---
    public int restoreUser(int id) {
        String sql = "UPDATE user SET is_delete = false WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    // --- NEW METHODS FOR ROLE-BASED ACCESS ---
    
    // --- Find all users ordered by creation date ---
    public List<UserBean> findAllByOrderByCreatedAtDesc() {
        String sql = "SELECT * FROM user WHERE is_delete = 0 ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            UserBean u = new UserBean();
            u.setId(rs.getInt("id"));
            u.setName(rs.getString("name"));
            u.setEmail(rs.getString("email"));
            u.setPassword(rs.getString("password"));
            u.setRole(rs.getInt("role"));
            u.setGender(rs.getString("gender"));
            u.setStaffId(rs.getString("staff_id"));
            u.setCreatedAt(rs.getTimestamp("created_at"));
            u.setIsDelete(rs.getInt("is_delete"));
            u.setOtpCode(rs.getString("otp_code"));
            u.setOtpExpiry(rs.getTimestamp("otp_expiry"));
            return u;
        });
    }

    // --- Find users excluding specific role ---
    public List<UserBean> findByRoleNot(Integer role) {
        String sql = "SELECT * FROM user WHERE is_delete = 0 AND role != ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            UserBean u = new UserBean();
            u.setId(rs.getInt("id"));
            u.setName(rs.getString("name"));
            u.setEmail(rs.getString("email"));
            u.setPassword(rs.getString("password"));
            u.setRole(rs.getInt("role"));
            u.setGender(rs.getString("gender"));
            u.setStaffId(rs.getString("staff_id"));
            u.setCreatedAt(rs.getTimestamp("created_at"));
            u.setIsDelete(rs.getInt("is_delete"));
            u.setOtpCode(rs.getString("otp_code"));
            u.setOtpExpiry(rs.getTimestamp("otp_expiry"));
            return u;
        }, role);
    }

    // --- Count non-super-admin users ---
    public Long countNonSuperAdminUsers() {
        String sql = "SELECT COUNT(*) FROM user WHERE is_delete = 0 AND role != 1";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    // --- Count all users (including super admins) ---
    public Long countAllUsers() {
        String sql = "SELECT COUNT(*) FROM user WHERE is_delete = 0";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    // --- NEW OTP METHODS ---
    
    /// Update OTP code and expiry
    public int updateOtp(String email, String otpCode, java.util.Date otpExpiry) {
        String sql = "UPDATE user SET otp_code = ?, otp_expiry = ? WHERE email = ? AND is_delete = 0";
        return jdbcTemplate.update(sql, otpCode, new Timestamp(otpExpiry.getTime()), email);
    }

    // Clear OTP after successful reset
    public int clearOtp(String email) {
        String sql = "UPDATE user SET otp_code = NULL, otp_expiry = NULL WHERE email = ?";
        return jdbcTemplate.update(sql, email);
    }

    // Verify OTP - Fixed method
    public boolean verifyOtp(String email, String otpCode) {
        try {
            String sql = "SELECT COUNT(*) FROM user WHERE email = ? AND otp_code = ? AND otp_expiry > NOW() AND is_delete = 0";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email, otpCode);
            return count != null && count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}