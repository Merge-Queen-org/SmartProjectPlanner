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
import static org.mockito.Mockito.*;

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
    void showOverview() throws Exception{
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("dashboard"));
    }
}
