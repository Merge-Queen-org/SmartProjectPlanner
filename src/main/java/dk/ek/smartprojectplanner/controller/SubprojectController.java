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
        model.addAttribute("subproject", new Subproject());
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
        model.addAttribute("taskCount", tasks.size());
        model.addAttribute("totalHours", taskService.totalHours(tasks));

        return "seeAllSubprojects";
    }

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
