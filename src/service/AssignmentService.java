
package src.service;

import java.sql.Timestamp;
import java.util.List;

import src.dao.AssignmentDAO;
import src.dao.impl.AssignmentDAOImpl;
import src.model.Assignment;
import src.model.AssignmentStatus;
import src.model.Proposal;
import src.model.ProposalStatus;
import src.model.Project;
import src.model.User;
import src.model.Buyer;
import src.model.Seller;

public class AssignmentService {

    private final AssignmentDAO assignmentDAO;
    private final ProposalService proposalService;
    private final ProjectService projectService;
    private final UserService userService;

    public AssignmentService(
            ProposalService proposalService,
            ProjectService projectService,
            UserService userService) {

        if (proposalService == null ||
                projectService == null ||
                userService == null) {

            throw new IllegalArgumentException(
                    "All services are required.");
        }

        this.assignmentDAO = new AssignmentDAOImpl();
        this.proposalService = proposalService;
        this.projectService = projectService;
        this.userService = userService;
    }

    public Assignment createFromAcceptedProposal(int proposalId) {

        Proposal proposal = proposalService.getProposalById(proposalId);

        if (proposal == null ||
                proposal.getStatus() != ProposalStatus.ACCEPTED) {

            throw new IllegalArgumentException(
                    "Only accepted proposals can create assignments.");
        }

        if (assignmentDAO.getAllAssignments().stream()
                .anyMatch(a -> a.getProposalId() == proposalId)) {

            throw new IllegalArgumentException(
                    "Assignment already exists for this proposal.");
        }

        Project project = projectService.getProjectById(proposal.getProjectId());

        if (project == null) {
            throw new IllegalArgumentException("Project not found.");
        }

        User client = userService.getUserById(project.getClientId());
        User freelancer = userService.getUserById(proposal.getFreelancerId());

        if (!(client instanceof Buyer) || !client.isActive()) {
            throw new IllegalArgumentException(
                    "Invalid or inactive client.");
        }

        if (!(freelancer instanceof Seller) || !freelancer.isActive()) {
            throw new IllegalArgumentException(
                    "Invalid or inactive freelancer.");
        }

        Assignment assignment = new Assignment(
                0,
                project.getProjectId(),
                proposal.getProposalId(),
                project.getClientId(),
                proposal.getFreelancerId(),
                proposal.getProposedBudget(),
                new Timestamp(System.currentTimeMillis()),
                project.getDeadline(),
                null,
                AssignmentStatus.NOT_STARTED);

        int generatedId = assignmentDAO.saveAssignment(assignment);

        if (generatedId <= 0) {
            throw new RuntimeException("Assignment creation failed.");
        }

        return getAssignmentById(generatedId);
    }

    public Assignment getAssignmentById(int assignmentId) {
        return assignmentDAO.getAssignmentById(assignmentId).orElse(null);
    }

    public List<Assignment> getAllAssignments() {
        return assignmentDAO.getAllAssignments();
    }

    public List<Assignment> getAssignmentsByProject(int projectId) {
        return assignmentDAO.getAssignmentsByProject(projectId);
    }

    public List<Assignment> getAssignmentsByClient(int clientId) {
        return assignmentDAO.getAssignmentsByClient(clientId);
    }

    public List<Assignment> getAssignmentsByFreelancer(int freelancerId) {
        return assignmentDAO.getAssignmentsByFreelancer(freelancerId);
    }

    public boolean updateStatus(
            int assignmentId,
            AssignmentStatus newStatus) {

        Assignment assignment = getAssignmentById(assignmentId);

        if (assignment == null || newStatus == null) {
            return false;
        }

        AssignmentStatus currentStatus = assignment.getStatus();

        if (currentStatus == AssignmentStatus.COMPLETED ||
                currentStatus == AssignmentStatus.CANCELLED) {
            return false;
        }

        Timestamp completionDate = assignment.getCompletionDate();

        if (newStatus == AssignmentStatus.IN_PROGRESS) {

            if (currentStatus != AssignmentStatus.NOT_STARTED) {
                return false;
            }

        } else if (newStatus == AssignmentStatus.COMPLETED) {

            if (currentStatus != AssignmentStatus.IN_PROGRESS) {
                return false;
            }

            completionDate = new Timestamp(System.currentTimeMillis());

        } else if (newStatus == AssignmentStatus.CANCELLED) {

            // Cancellation allowed for non-terminal assignments.

        } else {
            return false;
        }

        return assignmentDAO.updateStatus(
                assignmentId, newStatus, completionDate);
    }

    public int getTotalAssignments() {
        return assignmentDAO.getAllAssignments().size();
    }

    public int getAssignmentCountByStatus(AssignmentStatus status) {

        if (status == null) {
            return 0;
        }

        return assignmentDAO.countByStatus(status);
    }

    public int getCompletedAssignments() {
        return getAssignmentCountByStatus(AssignmentStatus.COMPLETED);
    }

    public int getActiveAssignments() {
        return getAssignmentCountByStatus(AssignmentStatus.IN_PROGRESS);
    }
}
