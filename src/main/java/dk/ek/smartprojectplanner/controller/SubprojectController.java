package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import dk.ek.smartprojectplanner.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class SubprojectController {

    private final ProjectService projectService;
    private final SubprojectService subprojectService;
    private final TaskService taskService;

    public SubprojectController(ProjectService projectService, SubprojectService subprojectService,
                                TaskService taskService) { // constructor injection
        this.projectService = projectService;
        this.subprojectService = subprojectService;
        this.taskService = taskService;
    }

    // Vis formularen
    @GetMapping("/projects/{projectId}/subprojects/create")
    public String createSubprojects(@PathVariable int projectId, Model model) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) return "redirect:/projects";
        model.addAttribute("project", project);
        return "createSubproject";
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
    // Gem delprojektet
    @PostMapping("/projects/{projectId}/subprojects/create")
    public String createSubproject(@PathVariable int projectId,
                                   @RequestParam String subprojectName,
                                   @RequestParam(required = false) String subprojectDescription,
                                   Model model) {

        // nyt delprojekt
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


    // gemmer ændringerne
    @PostMapping("/subprojects/{subprojectId}/update")
    public String updateSubproject(@PathVariable int subprojectId,
                                   @RequestParam String subprojectName,
                                   @RequestParam (required = false) String subprojectDescription) {
        // henter det gamle delprojekt
        Subproject existingSubproject = subprojectService.findSubprojectById(subprojectId);
        if (existingSubproject == null) return "redirect:/projects";
        subprojectService.updateSubproject(subprojectId, new Subproject(subprojectId, existingSubproject.getProjectId(),
                subprojectName,subprojectDescription));
        return "redirect:/projects/" + existingSubproject.getProjectId() + "/subprojects/all";
    }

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

    // sletter delprojektet
    @PostMapping("/subprojects/{subprojectId}/delete")
    public String deleteSubproject(@PathVariable int subprojectId) {
        Subproject subproject = subprojectService.findSubprojectById(subprojectId);
        if (subproject == null) return "redirect:/projects";
        subprojectService.deleteSubproject(subprojectId);
        return "redirect:/projects/" + subproject.getProjectId() + "/subprojects/all";
    }
}

