package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Employee;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.model.Subtask;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.model.TaskPriority;
import dk.ek.smartprojectplanner.model.TaskStatus;
import dk.ek.smartprojectplanner.service.SubprojectService;
import dk.ek.smartprojectplanner.service.TaskService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
public class TaskController {

    private final TaskService taskService;
    private final SubprojectService subprojectService;

    public TaskController(TaskService taskService, SubprojectService subprojectService) {
        this.taskService = taskService;
        this.subprojectService = subprojectService;
    }

    // Vis formularen
    @GetMapping("/subprojects/{subprojectId}/tasks/create")
    public String showCreateTask(@PathVariable int subprojectId, Model model) {
        model.addAttribute("subprojectId", subprojectId);
        // bruges af x-knappen til at gå tilbage til subprojektets projekt
        Subproject subproject = subprojectService.findSubprojectById(subprojectId);
        if (subproject != null) {
            model.addAttribute("projectId", subproject.getProjectId());
        }
        model.addAttribute("employees", taskService.findAllEmployees());
        return "create-task";
    }

    // Gem opgaven
    @PostMapping("/subprojects/{subprojectId}/tasks/create")
    public String createTask(@PathVariable int subprojectId,
                             @RequestParam String name,
                             @RequestParam(required = false) String assignee,
                             @RequestParam TaskStatus taskStatus,
                             @RequestParam TaskPriority priority,
                             @RequestParam(required = false) String description,
                             @RequestParam int hours,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate) {
        Task task = new Task(0, subprojectId, taskService.resolveEmployeeId(assignee), name, taskStatus, priority, description, hours, startDate, dueDate);
        // ny opgave
        taskService.createTask(task);
        // gem
        return "redirect:/projects";
        // tilbage til forsiden
    }

    // viser edit-siden med taskens data
    @GetMapping("/tasks/{taskId}/edit")
    public String showEditTask(@PathVariable int taskId, Model model) {
        Task task = taskService.findTaskById(taskId);
        List<Employee> employees = taskService.findAllEmployees();
        model.addAttribute("task", task);

        model.addAttribute("employees", employees);
        model.addAttribute("assigneeName", taskService.findEmployeeName(task.getEmployeeId()));
        model.addAttribute("taskStatuses", TaskStatus.values());
        model.addAttribute("priorities", TaskPriority.values());
        return "edit-task";
    }

    // gemmer ændringerne
    @PostMapping("/tasks/{taskId}/edit")
    public String editTask(@PathVariable int taskId, @RequestParam String name,
                           @RequestParam(required = false) String assignee,
                           @RequestParam TaskStatus taskStatus, @RequestParam TaskPriority priority,
                           @RequestParam(required = false) String description, @RequestParam int hours,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate) {

        // henter den gamle task

        Task task = taskService.findTaskById(taskId);


        task.setTaskName(name);
        task.setEmployeeId(taskService.resolveEmployeeId(assignee));
        task.setTaskStatus(taskStatus);
        task.setPriority(priority);
        task.setTaskDescription(description);
        task.setTaskEstimatedHours(hours);
        task.setTaskStartDate(startDate);
        task.setTaskDueDate(dueDate);
        // gemmer den nye ændring
        taskService.updateTask(task);
        return "redirect:/projects";
    }

    // gemmer en ny subtask og går tilbage til edit-siden
    @PostMapping("/tasks/{taskId}/subtasks/create")
    public String createSubtask(@PathVariable int taskId, @RequestParam String subtaskName) {
        Subtask subtask = new Subtask(0, taskId, subtaskName, false);
        // ny subtask, ikke færdig
        taskService.createSubtask(subtask);
        Task task = taskService.findTaskById(taskId);
        return "redirect:/subprojects/" + task.getSubprojectId() + "/tasks";
    }

    // viser alle tasks for et subprojekt
    @GetMapping("/subprojects/{subprojectId}/tasks")
    public String showTasks(@PathVariable int subprojectId, Model model) {
        model.addAttribute("tasks", taskService.findTasksBySubprojectId(subprojectId));
        model.addAttribute("subtasks", taskService.findSubtasksBySubprojectId(subprojectId));
        model.addAttribute("subprojectId", subprojectId);
        return "tasks";
    }

    // sletter en subtask og går tilbage til tasks-siden
    @PostMapping("/subtasks/{subtaskId}/delete")
    public String deleteSubtask(@PathVariable int subtaskId, @RequestParam int subprojectId) {
        taskService.deleteSubtask(subtaskId);
        return "redirect:/subprojects/" + subprojectId + "/tasks";
    }
    
}
