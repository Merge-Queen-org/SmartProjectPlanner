package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.ProjectSummary;
import dk.ek.smartprojectplanner.service.DashboardService;
import dk.ek.smartprojectplanner.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
/**
 * Controller responsible for handling project-related web requests.
 * It communicates with ProjectService and DashboardService
 * and returns the appropriate Thymeleaf views.
 */
@Controller
public class ProjectController {

    private final ProjectService projectService;

    private final DashboardService dashboardService;

    /**
     * Creates a ProjectController with the required services.
     * @param projectService handles project-related operations
     * @param dashboardService handles dashboard calculations
     */
    public ProjectController(ProjectService projectService, DashboardService dashboardService) { // constructor injection
        this.projectService = projectService;
        this.dashboardService = dashboardService;
    }
    /**
     * Displays the home page.
     *
     * @return the index view
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * Displays all projects.
     * @param model the model to add attributes to
     * @return the projects view
     */
    @GetMapping("/projects")
    public String showProjects(Model model) {

        model.addAttribute(
                "projects",
                projectService.getAllProjectSummaries()
        );

        return "projects";
    }

    /**
     * Displays the dashboard overview.
     *
     * @param model the model to add attributes to
     * @return the dashboard view
     */
    @GetMapping("/dashboard")
    public String showOverview(Model model) {
        List<ProjectSummary> summaries = projectService.getAllProjectSummaries();
        model.addAttribute("dashboard", summaries);
        model.addAttribute("totalHours", dashboardService.totalEstimatedHours(summaries));
        model.addAttribute("hoursPerDay", dashboardService.totalHoursPerWorkingDay(summaries));
        model.addAttribute("projectsAtRisk",
                dashboardService.projectAtRisk(summaries));

        return "dashboard";
    }

    // viser "er du sikker?" siden
    /**
     * Displays a confirmation page before deleting a project.
     *
     * @param projectId the ID of the project to delete
     * @param model passes the selected project to the view
     * @return the delete confirmation view
     */
    @GetMapping("/projects/{projectId}/delete")
    public String showDeleteProject(@PathVariable int projectId, Model model) {
        model.addAttribute("project", projectService.getProjectById(projectId));
        return "delete-project";
    }

    // User story: Delete project
    /**
     * Deletes a project and redirects to the project overview.
     *
     * @param projectId the ID of the project to delete
     * @return a redirect to the projects page
     */
    @PostMapping("/projects/{projectId}/delete")
    public String deleteProject(@PathVariable int projectId) {
        projectService.deleteProject(projectId);
        return "redirect:/projects";
    }

    // User story: Edit project
    /**
     * Displays the edit form for an existing project.
     *
     * @param id the ID of the project to edit
     * @param model passes the project and available offices to the view
     * @return the edit project view, or redirects if the project does not exist
     */
    @GetMapping("/projects/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {

        Project project = projectService.getProjectById(id);

        if (project == null) {
            return "redirect:/projects";
        }

        model.addAttribute("project", project);
        model.addAttribute("offices", projectService.getAllOffices());

        return "editProjects";
    }


    //Save edited project
    /**
     * Updates an existing project with the submitted form data.
     *
     * @param id the ID of the project to update
     * @param project the project containing the submitted form data
     * @param result contains validation results
     * @return a redirect to the projects page
     */
    @PostMapping("/projects/edit/{id}")
    public String editProject(@PathVariable int id, @Valid @ModelAttribute Project project, BindingResult result) {


        projectService.editProject(id, project);
        return "redirect:/projects";
    }

    //Display create project form
    /**
     * we want a dropdown containing Copenhagen, Oslo,New Jersey,
     * Los Angeles and Dallas,we need to retrieve the offices from
     * the database and send them to the HTML page.
     * @param model passes the available offices to the view
     * @return the create project view
     * */
    @GetMapping("/projects/create")
    public String showCreateProjectForm(Model model) {
        model.addAttribute("offices", //"offices" is the name we give the data.
                projectService.getAllOffices()); // retrieves the offices from MySQL.
        return "createProject";
    }

    //Save the new project
    //@ModelAttribute receives the project information from the HTML form and maps it to a Project object.
    @PostMapping("/projects/create")
    public String createProject(@Valid @ModelAttribute Project project, BindingResult result, Model model) {
//@Valid activates the validation when the form is submitted.
        //BindingResult catches the validation errors.
        if (result.hasErrors()){
            model.addAttribute("offices",projectService.getAllOffices());
            return "createProject";
        }
        projectService.createProject(project);
        return "redirect:/projects";
    }
}


