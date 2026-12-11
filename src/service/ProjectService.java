
package src.service;

import java.sql.Timestamp;
import java.util.List;

import src.dao.ProjectDAO;
import src.model.Project;
import src.model.ProjectStatus;
import src.model.User;
import src.model.Buyer;
// import src.util.ValidationUtil;

public class ProjectService {

    private final ProjectDAO projectDAO;
    private final UserService userService;

    public ProjectService(ProjectDAO projectDAO, UserService userService) {
        this.projectDAO = projectDAO;
        this.userService = userService;
    }

    private boolean isValidClient(int clientId) {
        User user = userService.getUserById(clientId);
        return user instanceof Buyer && user.isActive();
    }

    public Project createProject(int clientId, String title,
            String description, double minBudget, double maxBudget,
            Timestamp deadline) {

        if (!isValidClient(clientId)) {
            throw new IllegalArgumentException("Invalid client.");
        }

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Project title is required.");
        }

        if (title.length() > 150) {
            throw new IllegalArgumentException("Project title cannot exceed 150 characters.");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Project description is required.");
        }

        if (!Double.isFinite(minBudget) || !Double.isFinite(maxBudget)
                || minBudget <= 0 || maxBudget < minBudget) {
            throw new IllegalArgumentException("Invalid project budget range.");
        }

        if (deadline == null || !deadline.after(new Timestamp(System.currentTimeMillis()))) {
            throw new IllegalArgumentException("Deadline must be in the future.");
        }

        Project project = new Project(
                0,
                clientId,
                title.trim(),
                description.trim(),
                minBudget,
                maxBudget,
                deadline,
                ProjectStatus.OPEN,
                null,
                null
        );

        int projectId = projectDAO.saveProject(project);

        if (projectId <= 0) {
            throw new RuntimeException("Project creation failed.");
        }

        return getProjectById(projectId);
    }

    public Project getProjectById(int projectId) {
        return projectDAO.getProjectById(projectId).orElse(null);
    }

    public List<Project> getAllProjects() {
        return projectDAO.getAllProjects();
    }

    public List<Project> getProjectsByClient(int clientId) {
        return projectDAO.getProjectsByClient(clientId);
    }

    public List<Project> getOpenProjects() {
        return projectDAO.getOpenProjects();
    }

    public List<Project> searchProjects(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getOpenProjects();
        }

        return projectDAO.searchProjects(keyword.trim());
    }

    public boolean updateProject(int projectId, int clientId,
            String title, String description,
            double minBudget, double maxBudget,
            Timestamp deadline) {

        Project project = getProjectById(projectId);

        if (project == null || project.getClientId() != clientId) {
            return false;
        }

        if (!isValidClient(clientId) || project.getStatus() != ProjectStatus.OPEN) {
            return false;
        }

        if (title == null || title.trim().isEmpty()
                || title.length() > 150
                || description == null || description.trim().isEmpty()
                || !Double.isFinite(minBudget)
                || !Double.isFinite(maxBudget)
                || minBudget <= 0 || maxBudget < minBudget
                || deadline == null
                || !deadline.after(new Timestamp(System.currentTimeMillis()))) {
            return false;
        }

        project.setTitle(title.trim());
        project.setDescription(description.trim());
        project.setMinBudget(minBudget);
        project.setMaxBudget(maxBudget);
        project.setDeadline(deadline);

        return projectDAO.updateProject(project);
    }

    public boolean cancelProject(int projectId, int clientId) {

        Project project = getProjectById(projectId);

        if (project == null || project.getClientId() != clientId) {
            return false;
        }

        if (!isValidClient(clientId)
                || project.getStatus() == ProjectStatus.COMPLETED
                || project.getStatus() == ProjectStatus.CANCELLED) {
            return false;
        }

        return projectDAO.updateProjectStatus(
                projectId, ProjectStatus.CANCELLED.name());
    }

    public boolean updateProjectStatus(int projectId, ProjectStatus newStatus) {

        Project project = getProjectById(projectId);

        if (project == null || newStatus == null) {
            return false;
        }

        if (project.getStatus() == ProjectStatus.COMPLETED
                || project.getStatus() == ProjectStatus.CANCELLED) {
            return false;
        }

        if (newStatus == ProjectStatus.OPEN) {
            return false;
        }

        return projectDAO.updateProjectStatus(projectId, newStatus.name());
    }
}
