package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Office;
import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.ProjectSummary;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final CalculateService calculateService;

    public ProjectService(ProjectRepository projectRepository, CalculateService calculateService) {
        this.projectRepository = projectRepository;
        this.calculateService = calculateService;
    }

    public List<Subproject> getSubProjectsByProjectId(int projectId) {
        return projectRepository.findSubprojectsByProjectId(projectId);
    }

    public void createProject(Project project) {
    projectRepository.createProject(project);
    }
    public List<Office> getAllOffices() {
        return projectRepository.findAllOffices();
    }

    public void deleteProject(int projectId) {
        projectRepository.deleteProject(projectId);
    }


    public Project getProjectById(int projectId) {
        return projectRepository.findProjectByProjectId(projectId);
    }

    public void editProject(int projectId, Project project) {
        projectRepository.editProject(projectId, project);
    }

    public List<ProjectSummary> getAllProjectSummaries() {
        List<ProjectSummary> summaries = new ArrayList<>();

        for ( Project project : projectRepository.findAllProjects()){
            summaries.add(createSummery(project));
        }
        return summaries;
    }
    public int totalHours(List<Task> tasks) {
        int hours = 0;
        for (Task task : tasks) {
            hours += task.getTaskEstimatedHours();
        }
        return hours;
    }

    private ProjectSummary createSummery(Project project) {
        List<Task> tasks = projectRepository.findTasksByProjectId(project.getProjectId());

        double totalHours = totalHours(tasks);
        double remainingHours = calculateService.hoursLeft(tasks);
        int workingDays = calculateService.workingDaysUntilDeadline(LocalDate.now(), project.getProjectDeadline());
        double hoursPerDay = calculateService.hoursPerWorkingDay(remainingHours, workingDays);
        String risk = calculateService.isAtRisk(hoursPerDay) ? "AT RISK" : "OK";

        return new ProjectSummary(project, totalHours, remainingHours, tasks.size(),
                workingDays, hoursPerDay, risk);
    }
}
