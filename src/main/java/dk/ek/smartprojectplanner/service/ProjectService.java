package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.*;
import dk.ek.smartprojectplanner.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final CalculateService calculateService;
    private final TaskService taskService;

    public ProjectService(ProjectRepository projectRepository, CalculateService calculateService, TaskService taskService) {
        this.projectRepository = projectRepository;
        this.calculateService = calculateService;
        this.taskService = taskService;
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

    public List<Task> findTasksByProjectId(int projectId){
        return projectRepository.findTasksByProjectId(projectId);
    }

    // henter alle projekter med timer, arbejdsdage og risiko
    public List<ProjectSummary> getAllProjectSummaries() {
        List<ProjectSummary> summaries = new ArrayList<>();

        for ( Project project : projectRepository.findAllProjects()){
            summaries.add(createSummery(project));
        }
        return summaries;
    }

    // laver et overblik for ét projekt
    private ProjectSummary createSummery(Project project) {
        List<Task> tasks = projectRepository.findTasksByProjectId(project.getProjectId());

        double totalHours = taskService.totalHours(tasks);
        double remainingHours = calculateService.hoursLeft(tasks);
        int workingDays = calculateService.workingDaysUntilDeadline(LocalDate.now(), project.getProjectDeadline());
        double hoursPerDay = calculateService.hoursPerWorkingDay(remainingHours, workingDays);
        ProjectRisk risk = calculateService.isAtRisk(hoursPerDay) ? ProjectRisk.AT_RISK : ProjectRisk.ON_TRACK;

        return new ProjectSummary(project, totalHours, remainingHours, tasks.size(),
                workingDays, hoursPerDay, risk);
    }
}
