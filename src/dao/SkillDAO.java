
package src.dao;

import java.util.List;
import java.util.Optional;

import src.model.Skill;

public interface SkillDAO {

    int saveSkill(Skill skill);

    Optional<Skill> getSkillById(int skillId);

    Optional<Skill> getSkillByName(String skillName);

    List<Skill> getAllSkills();

    List<Skill> getSkillsByProject(int projectId);

    boolean addSkillToProject(int projectId, int skillId);

    boolean removeSkillFromProject(int projectId, int skillId);

    boolean deleteSkill(int skillId);
}
