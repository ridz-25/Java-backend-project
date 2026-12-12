
package src.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import src.dao.AssignmentDAO;
import src.model.Assignment;
import src.model.AssignmentStatus;
import src.util.DBConnection;

public class AssignmentDAOImpl implements AssignmentDAO {

    private static final String BASE_QUERY = "SELECT a.assignment_id, a.project_id, a.proposal_id, " +
            "p.client_id, a.freelancer_id, pr.proposed_budget, " +
            "a.assigned_at, p.deadline, a.completed_at, a.status " +
            "FROM assignments a " +
            "JOIN projects p ON a.project_id = p.project_id " +
            "JOIN proposals pr ON a.proposal_id = pr.proposal_id ";

    @Override
    public int saveAssignment(Assignment assignment) {

        String sql = "INSERT INTO assignments " +
                "(project_id, proposal_id, freelancer_id, status, completed_at) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, assignment.getProjectId());
            ps.setInt(2, assignment.getProposalId());
            ps.setInt(3, assignment.getFreelancerId());
            ps.setString(4, assignment.getStatus().name());
            ps.setTimestamp(5, assignment.getCompletionDate());

            if (ps.executeUpdate() == 0) {
                return 0;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error saving assignment", e);
        }

        return 0;
    }

    @Override
    public Optional<Assignment> getAssignmentById(int assignmentId) {

        return executeQuery(
                BASE_QUERY + "WHERE a.assignment_id = ?", assignmentId).stream().findFirst();
    }

    @Override
    public List<Assignment> getAllAssignments() {
        return executeQuery(BASE_QUERY);
    }

    @Override
    public List<Assignment> getAssignmentsByProject(int projectId) {
        return executeQuery(
                BASE_QUERY + "WHERE a.project_id = ?", projectId);
    }

    @Override
    public List<Assignment> getAssignmentsByClient(int clientId) {
        return executeQuery(
                BASE_QUERY + "WHERE p.client_id = ?", clientId);
    }

    @Override
    public List<Assignment> getAssignmentsByFreelancer(int freelancerId) {
        return executeQuery(
                BASE_QUERY + "WHERE a.freelancer_id = ?", freelancerId);
    }

    @Override
    public boolean updateStatus(
            int assignmentId,
            AssignmentStatus status,
            Timestamp completionDate) {

        String sql = "UPDATE assignments SET status = ?, completed_at = ? " +
                "WHERE assignment_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setTimestamp(2, completionDate);
            ps.setInt(3, assignmentId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating assignment", e);
        }
    }

    @Override
    public int countByStatus(AssignmentStatus status) {

        String sql = "SELECT COUNT(*) FROM assignments WHERE status = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status.name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error counting assignments", e);
        }

        return 0;
    }

    private List<Assignment> executeQuery(String sql, Object... params) {

        List<Assignment> assignments = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    assignments.add(new Assignment(
                            rs.getInt("assignment_id"),
                            rs.getInt("project_id"),
                            rs.getInt("proposal_id"),
                            rs.getInt("client_id"),
                            rs.getInt("freelancer_id"),
                            rs.getDouble("proposed_budget"),
                            rs.getTimestamp("assigned_at"),
                            rs.getTimestamp("deadline"),
                            rs.getTimestamp("completed_at"),
                            AssignmentStatus.valueOf(rs.getString("status"))));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving assignments", e);
        }

        return assignments;
    }
}
