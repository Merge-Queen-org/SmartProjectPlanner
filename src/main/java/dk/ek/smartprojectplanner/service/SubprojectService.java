package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.repository.SubprojectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
/**
 * Service for handling subproject operations.
 */
@Service
public class SubprojectService {

    private final SubprojectRepository subprojectRepository;
    private final ProjectService projectService;

    /**
     * Creates a SubprojectService with the required services.
     * @param subprojectRepository handles database operations for subprojects
     * @param projectService handles project operations
     */
    public SubprojectService(SubprojectRepository subprojectRepository,
                             ProjectService projectService) {
        this.subprojectRepository = subprojectRepository;
        this.projectService = projectService;
    }

     /**
      * Gets all subprojects for a project.
      */
    public List<Subproject> getSubprojects(int projectId) {
        return projectService.getSubProjectsByProjectId(projectId);
    }

     /**
      * Validates and saves a new subproject.
      */
    public void saveNewSubproject(int projectId, Subproject subproject) {
        validateSubproject(subproject);
        subproject.setProjectId(projectId);
        subprojectRepository.saveNewSubproject(subproject);
    }

    /**
     * Checks if the subproject name and description are valid.
     */
    private void validateSubproject(Subproject subproject) {
        if (subproject.getSubprojectName() == null || subproject.getSubprojectName().isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        if (subproject.getSubprojectName().length() > 100) {
            throw new IllegalArgumentException("Name must be at most 100 characters");
        }
        if (subproject.getSubprojectDescription() != null && subproject.getSubprojectDescription().length() > 1000) {
            throw new IllegalArgumentException("Description must not be more than 1000 characters");
        }
    }

    /**
     * Finds a subproject by its ID.
     *
     * @param subprojectId the subproject ID
     * @return the subproject, or null if it is not found
     */
    public Subproject findSubprojectById(int subprojectId) {
        return subprojectRepository.findSubprojectById(subprojectId);
    }

    /**
     * Deletes a subproject by its ID.
     *
     * @param subprojectId the subproject ID
     * @return true if a row was deleted, false if the id was not found
     */
    @Transactional
    public boolean deleteSubproject(int subprojectId) {
        return subprojectRepository.deleteSubproject(subprojectId);
    }

    /**
     * Updates a subproject.
     * @param subprojectId the subproject ID
     * @param subproject the updated subproject
     * @return true if a row was updated, false if the id was not found
     */
    public boolean updateSubproject(int subprojectId, Subproject subproject) {
        return subprojectRepository.updateSubproject(subprojectId, subproject);
    }
}
