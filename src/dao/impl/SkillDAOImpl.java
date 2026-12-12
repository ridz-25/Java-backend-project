
package src.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import src.dao.SkillDAO;
import src.model.Skill;
import src.util.DBConnection;

public class SkillDAOImpl implements SkillDAO {

    @Override
    public int saveSkill(Skill skill) {
        String sql = "INSERT INTO skills (skill_name) VALUES (?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, skill.getSkillName());

            if (ps.executeUpdate() == 0) return 0;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error saving skill", e);
        }

        return 0;
    }

    @Override
    public Optional<Skill> getSkillById(int skillId) {
        String sql = "SELECT * FROM skills WHERE skill_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, skillId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapSkill(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving skill", e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Skill> getSkillByName(String skillName) {
        String sql = "SELECT * FROM skills WHERE skill_name = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, skillName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapSkill(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving skill", e);
        }

        return Optional.empty();
    }

    @Override
    public List<Skill> getAllSkills() {
        String sql = "SELECT * FROM skills ORDER BY skill_id";
        List<Skill> skills = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                skills.add(mapSkill(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving skills", e);
        }

        return skills;
    }

    @Override
    public List<Skill> getSkillsByProject(int projectId) {
        String sql =
                "SELECT s.skill_id, s.skill_name " +
                "FROM skills s " +
                "JOIN project_skills ps ON s.skill_id = ps.skill_id " +
                "WHERE ps.project_id = ?";

        List<Skill> skills = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skills.add(mapSkill(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving project skills", e);
        }

        return skills;
    }

    @Override
    public boolean addSkillToProject(int projectId, int skillId) {
        String sql =
                "INSERT INTO project_skills (project_id, skill_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            ps.setInt(2, skillId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error adding skill to project", e);
        }
    }

    @Override
    public boolean removeSkillFromProject(int projectId, int skillId) {
        String sql =
                "DELETE FROM project_skills WHERE project_id = ? AND skill_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            ps.setInt(2, skillId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error removing project skill", e);
        }
    }

    @Override
    public boolean deleteSkill(int skillId) {
        String sql = "DELETE FROM skills WHERE skill_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, skillId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting skill", e);
        }
    }

    private Skill mapSkill(ResultSet rs) throws SQLException {
        return new Skill(
                rs.getInt("skill_id"),
                rs.getString("skill_name")
        );
    }
}
