package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.model.Subtask;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import dk.ek.smartprojectplanner.service.TaskService;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private SubprojectService subprojectService;

    @Test
    void showCreateTask() throws Exception {
        when(subprojectService.findSubprojectById(2))
                .thenReturn(new Subproject(2, 5, "Test", "Description"));

        mockMvc.perform(get("/subprojects/2/tasks/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("create-task"))//checking that your controller returns the correct Thymeleaf HTML template.
                .andExpect(model().attribute("subprojectId", 2));

        verify(subprojectService).findSubprojectById(2);
        verify(taskService).findAllEmployees();
    }

    @Test
    void createTask() throws Exception {
        when(taskService.resolveEmployeeId(null)).thenReturn(0);
        mockMvc.perform(post("/subprojects/1/tasks/create")
                        .param("name", "Task 1")
                        .param("taskStatus", "TODO")
                        .param("priority", "HIGH")
                        .param("description", " this is a test too")
                        .param("hours", "45")
                        .param("startDate", "2026-11-15")
                        .param("dueDate", "2027-01-06"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"));

        verify(taskService).createTask(any(Task.class));
    }

    @Test
    void showEditTask() throws Exception {

        when(taskService.findTaskById(3)).thenReturn(new Task());
        when(taskService.findAllEmployees()).thenReturn(Collections.emptyList());// This creates an empty List.
        when(taskService.findEmployeeName(0)).thenReturn(""); // mock giver tomt navn
        //Collections is a built-in Java utility class from java.util.
        //It provides methods for working with collections such as Lists, Sets and Maps.

        mockMvc.perform(get("/tasks/3/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-task"))
                .andExpect(model().attributeExists("task"))
                .andExpect(model().attributeExists("employees"))
                .andExpect(model().attribute("assigneeName", ""));

        verify(taskService).findTaskById(3);
    }

    @Test
    void editTask() throws Exception {
        when(taskService.findTaskById(3)).thenReturn(new Task());
        mockMvc.perform(post("/tasks/3/edit")
                        .param("name", "test name updated")
                        .param("assignee", "jenny 007")
                        .param("taskStatus", "IN_PROGRESS")
                        .param("priority", "MEDIUM")
                        .param("description", "Updated description")
                        .param("hours", "20")
                        .param("startDate", "2026-11-15")
                        .param("dueDate", "2027-01-06"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"));

        verify(taskService).findTaskById(3);
        verify(taskService).updateTask(any(Task.class));
    }

    @Test
    void createSubtask() throws Exception {
        Task task = new Task();
        task.setSubprojectId(4);
        when(taskService.findTaskById(3)).thenReturn(task);

        mockMvc.perform(post("/tasks/3/subtasks/create")
                        .param("subtaskName", "Design Golden Starts"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/subprojects/4/tasks"));
        verify(taskService).createSubtask(any(Subtask.class));
    }

    @Test
    void showTasks() throws Exception {
        when(taskService.findTasksBySubprojectId(4)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/subprojects/4/tasks"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks"))
                .andExpect(model().attributeExists("tasks"))
                .andExpect(model().attribute("subprojectId", 4));

        verify(taskService).findTasksBySubprojectId(4);
    }
}
/*- attributeExists("tasks") checks that the tasks attribute exists.
- attribute("subprojectId", 4) checks that subprojectId
 exists and contains the correct integer value.
This way, showTasks() tests not only that the ID is added to the model,
 but also that it has the expected value.*/