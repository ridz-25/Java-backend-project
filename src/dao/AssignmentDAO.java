
package src.dao;

import java.util.List;
import java.util.Optional;

import src.model.Assignment;
import src.model.AssignmentStatus;

public interface AssignmentDAO {

    int saveAssignment(Assignment assignment);

    Optional<Assignment> getAssignmentById(int assignmentId);

    List<Assignment> getAllAssignments();

    List<Assignment> getAssignmentsByProject(int projectId);

    List<Assignment> getAssignmentsByClient(int clientId);

    List<Assignment> getAssignmentsByFreelancer(int freelancerId);

    boolean updateStatus(
            int assignmentId,
            AssignmentStatus status,
            java.sql.Timestamp completionDate);

    int countByStatus(AssignmentStatus status);
}
