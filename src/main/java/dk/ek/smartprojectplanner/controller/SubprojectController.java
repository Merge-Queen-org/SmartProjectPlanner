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

    @GetMapping("/projects/{projectId}/subprojects/create")
    public String createSubprojects(@PathVariable int projectId, Model model) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) return "redirect:/projects";
        model.addAttribute("project", project);
        return "createSubproject";
    }

    @PostMapping("/projects/{projectId}/subprojects/create")
    public String createSubproject(@PathVariable int projectId,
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


    @PostMapping("/subprojects/{subprojectId}/update")
    public String updateSubproject(@PathVariable int subprojectId,
                                   @RequestParam String subprojectName,
                                   @RequestParam (required = false) String subprojectDescription) {
        Subproject existingSubproject = subprojectService.findSubprojectById(subprojectId);
        if (existingSubproject == null) return "redirect:/projects";
        subprojectService.updateSubproject(subprojectId, new Subproject(subprojectId, existingSubproject.getProjectId(),
                subprojectName,subprojectDescription));
        return "redirect:/projects/" + existingSubproject.getProjectId() + "/subprojects/all";
    }

    @GetMapping("/subprojects/{subprojectId}/delete")
    public String showDeleteSubproject(@PathVariable int subprojectId, Model model) {
        Subproject subproject = subprojectService.findSubprojectById(subprojectId);
        if (subproject == null) return "redirect:/projects";
        Project project = projectService.getProjectById(subproject.getProjectId());
        if (project == null) return "redirect:/projects";
        model.addAttribute("project", project);
        model.addAttribute("subproject", subproject);
        List<Task> tasks = taskService.findTasksBySubprojectId(subprojectId);
        model.addAttribute("taskCount", tasks.size());
        model.addAttribute("totalHours", tasks.stream().mapToInt(Task::getTaskEstimatedHours).sum());
        return "deleteSubproject";
    }

    @PostMapping("/subprojects/{subprojectId}/delete")
    public String deleteSubproject(@PathVariable int subprojectId) {
        Subproject subproject = subprojectService.findSubprojectById(subprojectId);
        if (subproject == null) return "redirect:/projects";
        subprojectService.deleteSubproject(subprojectId);
        return "redirect:/projects/" + subproject.getProjectId() + "/subprojects/all";
    }
}

