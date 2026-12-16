package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import dk.ek.smartprojectplanner.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsible for handling web requests related to subprojects.
 *
 * It communicates with ProjectService, SubprojectService and TaskService
 * to create, display, update and delete subprojects.
 */
@Controller
public class SubprojectController {

    private final ProjectService projectService;
    private final SubprojectService subprojectService;
    private final TaskService taskService;

    /**
     * Constructs a SubprojectController with the required services.
     *
     * @param projectService handles operations related to projects
     * @param subprojectService handles operations related to subprojects
     * @param taskService handles operations related to tasks
     */
    public SubprojectController(ProjectService projectService, SubprojectService subprojectService,
                                TaskService taskService) { // constructor injection
        this.projectService = projectService;
        this.subprojectService = subprojectService;
        this.taskService = taskService;
    }

    /**
     * Displays the form for creating a new subproject.
     * First checks whether the project exists.
     *
     * @param projectId the ID of the project to which the subproject belongs
     * @param model used to pass project and subproject data to the view
     * @return the create subproject page, or redirects to the projects page if the project does not exist
     */
    // Vis formularen
    @GetMapping("/projects/{projectId}/subprojects/create")
    public String createSubprojects(@PathVariable int projectId, Model model) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) return "redirect:/projects";
        model.addAttribute("project", project);
        model.addAttribute("subproject", new Subproject());
        return "createSubproject";
    }

    /**
     * Displays all subprojects belonging to a specific project.
     * Also retrieves the number of tasks and the total estimated hours.
     *
     * @param projectId the ID of the project
     * @param model used to pass project, subprojects and task information to the view
     * @return the page showing all subprojects, or redirects to the projects page if the project does not exist
     */
    // See all subprojects (Jenny's page)
    @GetMapping("/projects/{projectId}/subprojects/all")
    public String getSubProjects(@PathVariable int projectId, Model model) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) return "redirect:/projects";

        model.addAttribute("subprojects", projectService.getSubProjectsByProjectId(projectId));
        model.addAttribute("projectId", projectId);
        model.addAttribute("project", project);
        List<Task> tasks = projectService.findTasksByProjectId(projectId);
        model.addAttribute("taskCount", tasks.size());
        model.addAttribute("totalHours", taskService.totalHours(tasks));

        return "seeAllSubprojects";
    }

    /**
     * Saves a new subproject for a specific project.
     * Checks for validation errors before saving.
     * If an IllegalArgumentException occurs, the error message is returned to the form.
     *
     * @param projectId the ID of the project to which the subproject belongs
     * @param subproject the subproject information submitted from the form
     * @param result contains validation results
     * @param model used to pass project and error information to the view
     * @return redirects to the subproject list after successful creation, or returns the form if an error occurs
     */
    // Gem delprojektet
    @PostMapping("/projects/{projectId}/subprojects/create")
    public String createSubproject(@PathVariable int projectId,
                                   @Valid @ModelAttribute("subproject") Subproject subproject,
                                   BindingResult result,
                                   Model model) {

        if (result.hasErrors()) {
            model.addAttribute("project", projectService.getProjectById(projectId));
            return "createSubproject";
        }
        try {
            subprojectService.saveNewSubproject(projectId, subproject);
            return "redirect:/projects/" + projectId + "/subprojects/all";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("project", projectService.getProjectById(projectId));
            model.addAttribute("error", exception.getMessage());
            return "createSubproject";
        }
    }

    /**
     * Displays the edit form for an existing subproject.
     * Retrieves both the subproject and its associated project.
     *
     * @param subprojectId the ID of the subproject to edit
     * @param model used to pass the subproject and project data to the view
     * @return the edit subproject page, or redirects to the projects page if the subproject or project does not exist
     */
    // viser edit-siden med delprojektets data
    @GetMapping("/subprojects/{subprojectId}/update")
    public String showUpdateSubprojectForm(@PathVariable int subprojectId, Model model) {
        Subproject subproject = subprojectService.findSubprojectById(subprojectId);
        if (subproject == null) return "redirect:/projects";
        Project project = projectService.getProjectById(subproject.getProjectId());
        if (project == null) return "redirect:/projects";
        model.addAttribute("project", project);
        model.addAttribute("subproject", subproject);
        return "editSubproject";
    }

    /**
     * Updates an existing subproject with the information submitted from the form.
     * Checks for validation errors before saving the changes.
     *
     * @param subprojectId the ID of the subproject to update
     * @param subproject the updated subproject information
     * @param result contains validation results
     * @param model used to pass project information back to the view if validation fails
     * @return redirects to the subproject list after a successful update, or returns the edit form if validation fails
     */
    // gemmer ændringerne
    @PostMapping("/subprojects/{subprojectId}/update")
    public String updateSubproject(@PathVariable int subprojectId,
                                   @Valid @ModelAttribute("subproject") Subproject subproject,
                                   BindingResult result, Model model) {
        // henter det gamle delprojekt
        Subproject existingSubproject = subprojectService.findSubprojectById(subprojectId);
        if (existingSubproject == null) return "redirect:/projects";

        int projectId = existingSubproject.getProjectId();
        subproject.setSubprojectId(subprojectId);
        subproject.setProjectId(projectId);

        if (result.hasErrors()) {
            model.addAttribute("project", projectService.getProjectById(projectId));
            return "editSubproject";
        }
        subprojectService.updateSubproject(subprojectId, subproject);
        return "redirect:/projects/" + projectId + "/subprojects/all";
    }

    /**
     * Displays the confirmation page before deleting a subproject.
     * Also retrieves the number of tasks and total estimated hours belonging to it.
     *
     * @param subprojectId the ID of the subproject to delete
     * @param model used to pass subproject, project and task information to the view
     * @return the delete confirmation page, or redirects to the projects page if the subproject or project does not exist
     */
    // viser "er du sikker?" siden
    @GetMapping("/subprojects/{subprojectId}/delete")
    public String showDeleteSubproject(@PathVariable int subprojectId, Model model) {
        Subproject subproject = subprojectService.findSubprojectById(subprojectId);
        if (subproject == null) return "redirect:/projects";

        Project project = projectService.getProjectById(subproject.getProjectId());
        if (project == null) return "redirect:/projects";
        model.addAttribute("project", project);
        model.addAttribute("subproject", subproject);

        // henter alle tasks for et subprojekt
        List<Task> tasks = taskService.findTasksBySubprojectId(subprojectId);
        model.addAttribute("taskCount", tasks.size());
        model.addAttribute("totalHours", taskService.totalHours(tasks));
        return "deleteSubproject";
    }

    /**
     * Deletes an existing subproject from the database.
     * After deletion, redirects to the list of subprojects belonging to its project.
     * @param subprojectId the ID of the subproject to delete
     * @return redirects to the subproject list, or to the projects page if the subproject does not exist
     */
    // sletter delprojektet
    @PostMapping("/subprojects/{subprojectId}/delete")
    public String deleteSubproject(@PathVariable int subprojectId) {
        Subproject subproject = subprojectService.findSubprojectById(subprojectId);
        if (subproject == null) return "redirect:/projects";
        subprojectService.deleteSubproject(subprojectId);
        return "redirect:/projects/" + subproject.getProjectId() + "/subprojects/all";
    }
}