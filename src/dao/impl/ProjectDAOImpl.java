
package src.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import src.dao.ProjectDAO;
import src.model.Project;
import src.model.ProjectStatus;
import src.util.DBConnection;

public class ProjectDAOImpl implements ProjectDAO {

    @Override
    public int saveProject(Project project) {

        String sql = "INSERT INTO projects "
                + "(client_id, title, description, min_budget, max_budget, deadline, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, project.getClientId());
            ps.setString(2, project.getTitle());
            ps.setString(3, project.getDescription());
            ps.setDouble(4, project.getMinBudget());
            ps.setDouble(5, project.getMaxBudget());
            ps.setTimestamp(6, project.getDeadline());
            ps.setString(7, project.getStatus().name());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                return 0;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error saving project", e);
        }

        return 0;
    }

    @Override
    public Optional<Project> getProjectById(int projectId) {

        String sql = "SELECT * FROM projects WHERE project_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapProject(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving project", e);
        }

        return Optional.empty();
    }

    @Override
    public List<Project> getAllProjects() {
        return executeProjectQuery("SELECT * FROM projects");
    }

    @Override
    public List<Project> getProjectsByClient(int clientId) {
        return executeProjectQuery(
                "SELECT * FROM projects WHERE client_id = ?", clientId);
    }

    @Override
    public List<Project> getOpenProjects() {
        return executeProjectQuery(
                "SELECT * FROM projects WHERE status = 'OPEN'");
    }

    @Override
    public List<Project> searchProjects(String keyword) {

        String sql = "SELECT * FROM projects "
                + "WHERE status = 'OPEN' AND "
                + "(LOWER(title) LIKE ? OR LOWER(description) LIKE ?)";

        String search = "%" + keyword.toLowerCase() + "%";

        return executeProjectQuery(sql, search, search);
    }

    @Override
    public boolean updateProject(Project project) {

        String sql = "UPDATE projects SET title = ?, description = ?, "
                + "min_budget = ?, max_budget = ?, deadline = ? "
                + "WHERE project_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, project.getTitle());
            ps.setString(2, project.getDescription());
            ps.setDouble(3, project.getMinBudget());
            ps.setDouble(4, project.getMaxBudget());
            ps.setTimestamp(5, project.getDeadline());
            ps.setInt(6, project.getProjectId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating project", e);
        }
    }

    @Override
    public boolean updateProjectStatus(int projectId, String status) {

        String sql = "UPDATE projects SET status = ? WHERE project_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, projectId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating project status", e);
        }
    }

    @Override
    public boolean deleteProject(int projectId) {
        return updateProjectStatus(projectId, ProjectStatus.CANCELLED.name());
    }

    private List<Project> executeProjectQuery(String sql, Object... params) {

        List<Project> projects = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    projects.add(mapProject(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving projects", e);
        }

        return projects;
    }

    private Project mapProject(ResultSet rs) throws SQLException {

        Timestamp deadline = rs.getTimestamp("deadline");

        return new Project(
                rs.getInt("project_id"),
                rs.getInt("client_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getDouble("min_budget"),
                rs.getDouble("max_budget"),
                deadline,
                ProjectStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at")
        );
    }
}
