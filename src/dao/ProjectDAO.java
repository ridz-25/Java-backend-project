
package src.dao;

import java.util.List;
import java.util.Optional;
import src.model.Project;

public interface ProjectDAO {

    int saveProject(Project project);

    Optional<Project> getProjectById(int projectId);

    List<Project> getAllProjects();

    List<Project> getProjectsByClient(int clientId);

    List<Project> getOpenProjects();

    List<Project> searchProjects(String keyword);

    boolean updateProject(Project project);

    boolean updateProjectStatus(int projectId, String status);

    boolean deleteProject(int projectId);
}
