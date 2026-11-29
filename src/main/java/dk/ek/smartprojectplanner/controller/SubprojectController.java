package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SubprojectController {

    private final ProjectService projectService;
    private final SubprojectService subprojectService;

    public SubprojectController(ProjectService projectService, SubprojectService subprojectService) { // constructor injection
        this.projectService = projectService;
        this.subprojectService = subprojectService;
    }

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
}
