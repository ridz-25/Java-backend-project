
package src.service;

import java.util.List;

import src.dao.SkillDAO;
import src.dao.impl.SkillDAOImpl;
import src.model.Skill;

public class SkillService {

    private final SkillDAO skillDAO;

    public SkillService() {
        this.skillDAO = new SkillDAOImpl();
    }

    public Skill addSkill(String skillName) {

        if (skillName == null || skillName.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name is required.");
        }

        skillName = skillName.trim();

        if (skillDAO.getSkillByName(skillName).isPresent()) {
            throw new IllegalArgumentException("Skill already exists.");
        }

        Skill skill = new Skill(0, skillName);

        int generatedId = skillDAO.saveSkill(skill);

        if (generatedId <= 0) {
            throw new RuntimeException("Skill creation failed.");
        }

        return skillDAO.getSkillById(generatedId).orElse(null);
    }

    public Skill getSkillById(int skillId) {
        return skillDAO.getSkillById(skillId).orElse(null);
    }

    public Skill getSkillByName(String skillName) {
        if (skillName == null || skillName.trim().isEmpty()) {
            return null;
        }

        return skillDAO.getSkillByName(skillName.trim()).orElse(null);
    }

    public List<Skill> getAllSkills() {
        return skillDAO.getAllSkills();
    }

    public List<Skill> getSkillsByProject(int projectId) {
        return skillDAO.getSkillsByProject(projectId);
    }

    public boolean addSkillToProject(int projectId, int skillId) {

        if (projectId <= 0 || skillId <= 0) {
            throw new IllegalArgumentException("Invalid project or skill ID.");
        }

        if (skillDAO.getSkillById(skillId).isEmpty()) {
            throw new IllegalArgumentException("Skill not found.");
        }

        return skillDAO.addSkillToProject(projectId, skillId);
    }

    public boolean removeSkillFromProject(int projectId, int skillId) {
        if (projectId <= 0 || skillId <= 0) {
            return false;
        }

        return skillDAO.removeSkillFromProject(projectId, skillId);
    }

    public boolean deleteSkill(int skillId) {
        if (skillId <= 0) {
            return false;
        }

        return skillDAO.deleteSkill(skillId);
    }
}
