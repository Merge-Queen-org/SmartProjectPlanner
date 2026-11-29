package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProjectController {

    private final ProjectService projectService;
    private final SubprojectService subprojectService;

    public ProjectController(ProjectService projectService, SubprojectService subprojectService) { // constructor injection
        this.projectService = projectService;
        this.subprojectService = subprojectService;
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

    @GetMapping("/overview")
    public String showOverview() {
        return "overview";
    }

    // See all subprojects (Jenny's page)
    @GetMapping("/projects/{projectId}/subprojects/all")
    public String getSubProjects(@PathVariable int projectId, Model model) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) return "redirect:/projects";

        model.addAttribute("subprojects",
                projectService.getSubProjectsByProjectId(projectId));

        model.addAttribute("projectId", projectId);

        model.addAttribute("project", project);

        return "seeAllSubprojects";
    }

    // Subprojects page with project summary (US6)
    @GetMapping("/projects/{projectId}/subprojects")
    public String showSubprojects(@PathVariable int projectId, Model model) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) return "redirect:/projects";

        model.addAttribute("subprojects", projectService.getSubProjectsByProjectId(projectId));
        model.addAttribute("project", project);
        model.addAttribute("taskCount", 3);
        model.addAttribute("totalHours", 5);
        return "subprojects";
    }

    @GetMapping("/projects/{projectId}/subprojects/create")
    public String createSubprojects(@PathVariable int projectId, Model model){
        Project project = projectService.getProjectById(projectId);
        if (project == null) return "redirect:/projects";
        model.addAttribute("project", project);
        return "createSubproject";
    }

    @PostMapping("/projects/{projectId}/subprojects/create")
    public String createSubproject (@PathVariable int projectId,
                                    @RequestParam String subprojectName,
                                    @RequestParam(required = false) String subprojectDescription,
                                    Model model) {

        Subproject subproject = new Subproject(0, projectId, subprojectName, subprojectDescription);
        try {
            subprojectService.saveNewSubproject(projectId, subproject);
            return "redirect:/projects/" + projectId + "/subprojects/all";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("project", projectService.getProjectById(projectId));
            model.addAttribute("error", exception.getMessage());
            return "createSubproject";
        }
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
        if (project == null) return "redirect:/projects";
        model.addAttribute("project", project);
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
    public String createProject(@ModelAttribute Project project) {
        projectService.createProject(project);
        return "redirect:/projects";
    }
}
