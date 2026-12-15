package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Employee;
import dk.ek.smartprojectplanner.model.Subtask;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // User story 5: Opret opgave
    public void createTask(Task task) {
        // send videre til repository
        taskRepository.createTask(task);
    }

    // henter en task
    public Task findTaskById(int taskId) {
        return taskRepository.findTaskById(taskId);
    }

    // gemmer ændringer
    public void updateTask(Task task) {
        taskRepository.updateTask(task);
    }

    // henter alle medarbejdere
    public List<Employee> findAllEmployees() {
        return taskRepository.findAllEmployees();
    }

    // finder medarbejder ud fra det indtastede navn, opretter hvis den ikke findes (0 = ingen)
    public int resolveEmployeeId(String name) {
        if (name == null || name.isBlank()) {
            return 0;
        }
        return taskRepository.findOrCreateEmployee(name.trim());
    }

    // gemmer en ny subtask
    public void createSubtask(Subtask subtask) {
        taskRepository.createSubtask(subtask);
    }

    // henter alle tasks for et subprojekt
    public List<Task> findTasksBySubprojectId(int subprojectId) {
        return taskRepository.findTasksBySubprojectId(subprojectId);
    }

    // henter navnet på en medarbejder
    public String findEmployeeName(int employeeId) {
        return taskRepository.findEmployeeName(employeeId);
    }

    // henter subtasks til et subprojekt
    public List<Subtask> findSubtasksBySubprojectId(int subprojectId) {
        return taskRepository.findSubtasksBySubprojectId(subprojectId);
    }

    // sletter en subtask
    public void deleteSubtask(int subtaskId) {
        taskRepository.deleteSubtask(subtaskId);
    }

    // lægger de estimerede timer sammen for en liste af tasks
    public int totalHours(List<Task> tasks) {
        int hours = 0;
        for (Task task : tasks) {
            hours += task.getTaskEstimatedHours();
        }
        return hours;
    }
}