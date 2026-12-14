package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.ProjectSummary;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.service.DashboardService;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import dk.ek.smartprojectplanner.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;
    private final SubprojectService subprojectService;
    private final DashboardService dashboardService;

    public ProjectController(ProjectService projectService, TaskService taskService, SubprojectService subprojectService,DashboardService dashboardService) { // constructor injection
        this.projectService = projectService;
        this.taskService = taskService;
        this.subprojectService = subprojectService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/projects")
    public String showProjects(Model model) {

        model.addAttribute(
                "projects",
                projectService.getAllProjectSummaries()
        );

        return "projects";
    }

    @GetMapping("/dashboard")
    public String showOverview(Model model) {
        List<ProjectSummary> summaries = projectService.getAllProjectSummaries();
        model.addAttribute("dashboard",summaries);
        model.addAttribute("totalHours",dashboardService.totalEstimatedHours(summaries));
        model.addAttribute("hoursPerDay",dashboardService.totalHoursPerWorkingDay(summaries));
        model.addAttribute("projectsAtRisk",
                dashboardService.projectAtRisk(summaries));

        return "dashboard";
    }

    // See all subprojects (Jenny's page)
    @GetMapping("/projects/{projectId}/subprojects/all")
    public String getSubProjects(@PathVariable int projectId, Model model) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) return "redirect:/projects";

        model.addAttribute("subprojects", projectService.getSubProjectsByProjectId(projectId));
        model.addAttribute("projectId", projectId);
        model.addAttribute("project", project);
        List<Task> tasks = projectService.findTasksByProjectId(projectId);
        model.addAttribute("taskCount", tasks.size() );
        model.addAttribute("totalHours", taskService.totalHours(tasks));

        return "seeAllSubprojects";
    }

    // viser "er du sikker?" siden
    @GetMapping("/projects/{projectId}/delete")
    public String showDeleteProject(@PathVariable int projectId, Model model) {
        model.addAttribute("project", projectService.getProjectById(projectId));
        return "delete-project";
    }

    // User story: Delete project
    @PostMapping("/projects/{projectId}/delete")
    public String deleteProject(@PathVariable int projectId) {
        projectService.deleteProject(projectId);
        return "redirect:/projects";
    }

    // User story: Edit project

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
    @PostMapping("/projects/edit/{id}")
    public String editProject(@PathVariable int id, @ModelAttribute Project project) {
        projectService.editProject(id, project);
        return "redirect:/projects";
    }

    //Display create project form
    /*we want a dropdown containing Copenhagen, Oslo,
     New Jersey, Los Angeles and Dallas,
    we need to retrieve the offices from
    the database and send them to the HTML page.*/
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
