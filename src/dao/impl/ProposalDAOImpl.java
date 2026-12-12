
package src.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import src.dao.ProposalDAO;
import src.model.Proposal;
import src.model.ProposalStatus;
import src.util.DBConnection;

public class ProposalDAOImpl implements ProposalDAO {

    @Override
    public int saveProposal(Proposal proposal) {

        String sql = "INSERT INTO proposals "
                + "(project_id, freelancer_id, cover_letter, proposed_budget, "
                + "estimated_days, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, proposal.getProjectId());
            ps.setInt(2, proposal.getFreelancerId());
            ps.setString(3, proposal.getCoverLetter());
            ps.setDouble(4, proposal.getProposedBudget());
            ps.setInt(5, proposal.getEstimatedDays());
            ps.setString(6, proposal.getStatus().name());

            if (ps.executeUpdate() == 0) {
                return 0;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error saving proposal", e);
        }

        return 0;
    }

    @Override
    public Optional<Proposal> getProposalById(int proposalId) {

        String sql = "SELECT * FROM proposals WHERE proposal_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, proposalId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapProposal(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving proposal", e);
        }

        return Optional.empty();
    }

    @Override
    public List<Proposal> getAllProposals() {
        return executeQuery("SELECT * FROM proposals");
    }

    @Override
    public List<Proposal> getProposalsByProject(int projectId) {
        return executeQuery(
                "SELECT * FROM proposals WHERE project_id = ?", projectId);
    }

    @Override
    public List<Proposal> getProposalsByFreelancer(int freelancerId) {
        return executeQuery(
                "SELECT * FROM proposals WHERE freelancer_id = ?", freelancerId);
    }

    @Override
    public boolean updateProposal(Proposal proposal) {

        String sql = "UPDATE proposals SET cover_letter = ?, "
                + "proposed_budget = ?, estimated_days = ? "
                + "WHERE proposal_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, proposal.getCoverLetter());
            ps.setDouble(2, proposal.getProposedBudget());
            ps.setInt(3, proposal.getEstimatedDays());
            ps.setInt(4, proposal.getProposalId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating proposal", e);
        }
    }

    @Override
    public boolean updateProposalStatus(int proposalId, String status) {

        String sql = "UPDATE proposals SET status = ? WHERE proposal_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, proposalId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating proposal status", e);
        }
    }

    @Override
    public boolean deleteProposal(int proposalId) {

        String sql = "DELETE FROM proposals WHERE proposal_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, proposalId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting proposal", e);
        }
    }

    private List<Proposal> executeQuery(String sql, Object... params) {

        List<Proposal> proposals = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    proposals.add(mapProposal(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving proposals", e);
        }

        return proposals;
    }

    private Proposal mapProposal(ResultSet rs) throws SQLException {

        return new Proposal(
                rs.getInt("proposal_id"),
                rs.getInt("project_id"),
                rs.getInt("freelancer_id"),
                rs.getString("cover_letter"),
                rs.getDouble("proposed_budget"),
                rs.getInt("estimated_days"),
                ProposalStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at"));
    }
}
