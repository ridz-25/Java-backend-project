
package src.dao;

import java.util.List;
import java.util.Optional;
import src.model.Proposal;

public interface ProposalDAO {

    int saveProposal(Proposal proposal);

    Optional<Proposal> getProposalById(int proposalId);

    List<Proposal> getAllProposals();

    List<Proposal> getProposalsByProject(int projectId);

    List<Proposal> getProposalsByFreelancer(int freelancerId);

    boolean updateProposal(Proposal proposal);

    boolean updateProposalStatus(int proposalId, String status);

    boolean deleteProposal(int proposalId);
}
