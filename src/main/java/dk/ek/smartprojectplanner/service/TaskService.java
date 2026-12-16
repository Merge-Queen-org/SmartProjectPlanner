package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Employee;
import dk.ek.smartprojectplanner.model.Subtask;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
/**Service for handling tasks, subtasks and employees.*/
@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /** Creates a new task.*/
    public void createTask(Task task) {
        // send videre til repository
        taskRepository.createTask(task);
    }

    /** Finds a task by its ID. */
    public Task findTaskById(int taskId) {
        return taskRepository.findTaskById(taskId);
    }

    /** Updates an existing task.*/
    public void updateTask(Task task) {
        taskRepository.updateTask(task);
    }

    /** Gets all employees.*/
    public List<Employee> findAllEmployees() {
        return taskRepository.findAllEmployees();
    }

    /** Finds an employee by name or creates a new one if not found.
     * Returns 0 if no name is provided.*/
    public int resolveEmployeeId(String name) {
        if (name == null || name.isBlank()) {
            return 0;
        }
        return taskRepository.findOrCreateEmployee(name.trim());
    }

    /** Creates a new subtask.*/
    public void createSubtask(Subtask subtask) {
        taskRepository.createSubtask(subtask);
    }

    /** Finds all tasks for a given subproject ID. */
    public List<Task> findTasksBySubprojectId(int subprojectId) {
        return taskRepository.findTasksBySubprojectId(subprojectId);
    }

    /** Finds the name of an employee by their ID. */
    public String findEmployeeName(int employeeId) {
        return taskRepository.findEmployeeName(employeeId);
    }

    /** Finds all subtasks for a given subproject ID. */
    public List<Subtask> findSubtasksBySubprojectId(int subprojectId) {
        return taskRepository.findSubtasksBySubprojectId(subprojectId);
    }

    /** Deletes a subtask by its ID. */
    public void deleteSubtask(int subtaskId) {
        taskRepository.deleteSubtask(subtaskId);
    }

    /** Calculates the total estimated hours for a list of tasks. */
    public int totalHours(List<Task> tasks) {
        int hours = 0;
        for (Task task : tasks) {
            hours += task.getTaskEstimatedHours();
        }
        return hours;
    }
}