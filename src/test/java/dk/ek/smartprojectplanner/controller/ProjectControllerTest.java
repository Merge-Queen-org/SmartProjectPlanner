package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.service.DashboardService;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import dk.ek.smartprojectplanner.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;// also imports never


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// starter kun controlleren

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private SubprojectService subprojectService;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private DashboardService dashboardService;

    // falsk service
    @Test
    void deleteProject_redirectsToProjects() throws Exception {

        // tryk på slet sender videre til projektlisten og tjekker at servicen bliver kaldt

        mockMvc.perform(post("/projects/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"));

        verify(projectService).deleteProject(1);
    }

    @Test
    void showCreateProjectForm() throws Exception {

        // Act & Assert
        mockMvc.perform(get("/projects/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("createProject"))
                .andExpect(model().attributeExists("offices"));
    }
    @Test
    // denne tester en valid input
    void createProject() throws Exception {

        mockMvc.perform(post("/projects/create")
                .param("officeId","1")
                .param("projectName","Project Jenny")
                .param("projectDescription","this is a test")
                .param("projectStartDate","2026-11-16")
                .param("projectDeadline", "2027-01-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"));

        verify(projectService).createProject(any(Project.class));
        //Project.class tells Mockito that the object must be of type Project.
    }
    @Test
    //denne test er til invalid input
    //vi tester en projekt uden navn
    void createProjectWithInvalidInput() throws Exception {

        mockMvc.perform(post("/projects/create")
                        .param("officeId", "1")
                        .param("projectName", "")
                        .param("projectDescription", "this is a test")
                        .param("projectStartDate", "2026-11-16")
                        .param("projectDeadline", "2027-01-31"))

                .andExpect(status().isOk())
                .andExpect(view().name("createProject"))
                .andExpect(model().attributeHasFieldErrors(
                        "project", "projectName"));

        verify(projectService, never()).createProject(any(Project.class));
    }
    @Test
    void showOverview() throws Exception{
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("dashboard"));
    }

    @Test
    void editProject_redirectsToProjects() throws Exception {

        mockMvc.perform(post("/projects/edit/1")
                        .param("officeId","1")
                        .param("projectName","Project Jenny")
                        .param("projectDescription","this is a test")
                        .param("projectStartDate","2026-11-16")
                        .param("projectDeadline", "2027-01-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"));

        verify(projectService).editProject(eq(1), any(Project.class));
    }

}
