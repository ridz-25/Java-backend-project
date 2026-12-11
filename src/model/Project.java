
package src.model;

import java.sql.Timestamp;

public class Project {

    private int projectId;
    private int clientId;
    private String title;
    private String description;
    private double minBudget;
    private double maxBudget;
    private Timestamp deadline;
    private ProjectStatus status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Project(int projectId, int clientId, String title,
            String description, double minBudget, double maxBudget,
            Timestamp deadline, ProjectStatus status,
            Timestamp createdAt, Timestamp updatedAt) {

        this.projectId = projectId;
        this.clientId = clientId;
        this.title = title;
        this.description = description;
        this.minBudget = minBudget;
        this.maxBudget = maxBudget;
        this.deadline = deadline;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getProjectId() {
        return projectId;
    }

    public int getClientId() {
        return clientId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getMinBudget() {
        return minBudget;
    }

    public double getMaxBudget() {
        return maxBudget;
    }

    public Timestamp getDeadline() {
        return deadline;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setTitle(String title) {
        this.title = title;
        updateTimestamp();
    }

    public void setDescription(String description) {
        this.description = description;
        updateTimestamp();
    }

    public void setMinBudget(double minBudget) {
        this.minBudget = minBudget;
        updateTimestamp();
    }

    public void setMaxBudget(double maxBudget) {
        this.maxBudget = maxBudget;
        updateTimestamp();
    }

    public void setDeadline(Timestamp deadline) {
        this.deadline = deadline;
        updateTimestamp();
    }

    public void updateStatus(ProjectStatus status) {
        this.status = status;
        updateTimestamp();
    }

    public void cancelProject() {
        updateStatus(ProjectStatus.CANCELLED);
    }

    public void completeProject() {
        updateStatus(ProjectStatus.COMPLETED);
    }

    public boolean isOpen() {
        return status == ProjectStatus.OPEN;
    }

    private void updateTimestamp() {
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }
}
