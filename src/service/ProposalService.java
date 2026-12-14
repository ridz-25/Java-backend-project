
package src.service;

import java.util.ArrayList;
import java.util.List;

import src.dao.ProposalDAO;
import src.dao.impl.ProposalDAOImpl;
import src.model.Proposal;
import src.model.ProposalStatus;
import src.model.Project;
import src.model.ProjectStatus;
import src.model.User;
import src.model.Seller;
import src.model.Buyer;
import src.util.ValidationUtil;

public class ProposalService {

    private final ProposalDAO proposalDAO;
    private final ProjectService projectService;
    private final UserService userService;

    public ProposalService(
            ProjectService projectService,
            UserService userService) {

        if (projectService == null || userService == null) {
            throw new IllegalArgumentException(
                    "ProjectService and UserService are required.");
        }

        this.proposalDAO = new ProposalDAOImpl();
        this.projectService = projectService;
        this.userService = userService;
        
}
    

    private boolean isValidFreelancer(int freelancerId) {

        User user = userService.getUserById(freelancerId);

        return user instanceof Seller && user.isActive();
    }

    public Proposal submitProposal(
            int projectId,
            int freelancerId,
            String coverLetter,
            double proposedBudget,
            int estimatedDays) {

        Project project = projectService.getProjectById(projectId);

        if (project == null || project.getStatus() != ProjectStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Project does not exist or is not open.");
        }

        if (!isValidFreelancer(freelancerId)) {
            throw new IllegalArgumentException(
                    "Invalid or inactive freelancer.");
        }

        if (ValidationUtil.isEmpty(coverLetter)) {
            throw new IllegalArgumentException(
                    "Cover letter is required.");
        }

        if (!Double.isFinite(proposedBudget) || proposedBudget <= 0) {
            throw new IllegalArgumentException(
                    "Proposed budget must be greater than zero.");
        }

        if (estimatedDays <= 0) {
            throw new IllegalArgumentException(
                    "Estimated days must be greater than zero.");
        }

        for (Proposal existing : proposalDAO.getProposalsByProject(projectId)) {

            if (existing.getFreelancerId() == freelancerId
                    && existing.isPending()) {

                throw new IllegalArgumentException(
                        "Freelancer already has a pending proposal for this project.");
            }
        }

        Proposal proposal = new Proposal(
                0,
                projectId,
                freelancerId,
                coverLetter.trim(),
                proposedBudget,
                estimatedDays,
                ProposalStatus.PENDING,
                null);

        int generatedId = proposalDAO.saveProposal(proposal);

        if (generatedId <= 0) {
            throw new RuntimeException("Proposal submission failed.");
        }

        return getProposalById(generatedId);
    }

    public Proposal getProposalById(int proposalId) {
        return proposalDAO.getProposalById(proposalId).orElse(null);
    }

    public List<Proposal> getAllProposals() {
        return proposalDAO.getAllProposals();
    }

    public List<Proposal> getProposalsByProject(int projectId) {
        return proposalDAO.getProposalsByProject(projectId);
    }

    public List<Proposal> getProposalsByFreelancer(int freelancerId) {
        return proposalDAO.getProposalsByFreelancer(freelancerId);
    }

    public List<Proposal> getPendingProposalsByProject(int projectId) {

        List<Proposal> result = new ArrayList<>();

        for (Proposal proposal : proposalDAO.getProposalsByProject(projectId)) {

            if (proposal.isPending()) {
                result.add(proposal);
            }
        }

        return result;
    }

    public boolean acceptProposal(int proposalId, int clientId) {

        Proposal proposal = getProposalById(proposalId);

        if (proposal == null || !proposal.isPending()) {
            return false;
        }

        Project project = projectService.getProjectById(
                proposal.getProjectId());

        if (project == null
                || project.getClientId() != clientId
                || project.getStatus() != ProjectStatus.OPEN) {
            return false;
        }

        User client = userService.getUserById(clientId);

        if (!(client instanceof Buyer) || !client.isActive()) {
            return false;
        }

        boolean accepted = proposalDAO.updateProposalStatus(
                proposalId, ProposalStatus.ACCEPTED.name());

        if (!accepted) {
            return false;
        }

        for (Proposal other : proposalDAO.getProposalsByProject(proposal.getProjectId())) {

            if (other.getProposalId() != proposalId
                    && other.isPending()) {

                proposalDAO.updateProposalStatus(
                        other.getProposalId(),
                        ProposalStatus.REJECTED.name());
            }
        }

        projectService.updateProjectStatus(
                project.getProjectId(),
                ProjectStatus.IN_PROGRESS);

        return true;
    }

    public boolean rejectProposal(int proposalId, int clientId) {

        Proposal proposal = getProposalById(proposalId);

        if (proposal == null || !proposal.isPending()) {
            return false;
        }

        Project project = projectService.getProjectById(
                proposal.getProjectId());

        if (project == null
                || project.getClientId() != clientId
                || project.getStatus() != ProjectStatus.OPEN) {
            return false;
        }

        User client = userService.getUserById(clientId);

        if (!(client instanceof Buyer) || !client.isActive()) {
            return false;
        }

        return proposalDAO.updateProposalStatus(
                proposalId, ProposalStatus.REJECTED.name());
    }

    public boolean withdrawProposal(int proposalId, int freelancerId) {

        Proposal proposal = getProposalById(proposalId);

        if (proposal == null
                || proposal.getFreelancerId() != freelancerId
                || !proposal.isPending()) {
            return false;
        }

        if (!isValidFreelancer(freelancerId)) {
            return false;
        }

        return proposalDAO.updateProposalStatus(
                proposalId, ProposalStatus.WITHDRAWN.name());
    }

    public int getTotalProposals() {
        return proposalDAO.getAllProposals().size();
    }

    public int getPendingProposalCount() {

        int count = 0;

        for (Proposal proposal : proposalDAO.getAllProposals()) {
            if (proposal.isPending()) {
                count++;
            }
        }

        return count;
    }
}
