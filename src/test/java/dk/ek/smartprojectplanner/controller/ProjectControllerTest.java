package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.doThrow;

// starter kun controlleren

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private SubprojectService subprojectService;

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
    void createSubprojects() throws Exception {
        when(projectService.getProjectById(2)).thenReturn(new Project());

        mockMvc.perform(get("/projects/2/subprojects/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("createSubproject"))
                .andExpect(model().attributeExists("project"));
    }

    @Test
    void createSubproject() throws Exception {

                mockMvc.perform(post("/projects/2/subprojects/create")
                                .param("subprojectName", "Kwan")
                                .param("subprojectDescription", "hckjsgfhw"))

                        .andExpect(status().is3xxRedirection())
                        .andExpect(redirectedUrl("/projects/2/subprojects/all"));

        verify(subprojectService).saveNewSubproject(eq(2), any(Subproject.class));
    }

    @Test
    void createSubprojects_redirectsWhenProjectNotFound() throws Exception {
    when(projectService.getProjectById(99)).thenReturn(null);
        mockMvc.perform(get("/projects/99/subprojects/create")
                        .param("subprojectName", "Kwan")
                        .param("subprojectDescription", "hckjsgfhw"))

                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"));
    }

    @Test
    void createSubproject_exceptionHandler() throws Exception {
            doThrow(new IllegalArgumentException("Name must not be blank"))
                    .when(subprojectService).saveNewSubproject(eq(2), any(Subproject.class));
        when(projectService.getProjectById(2)).thenReturn(new Project());

        mockMvc.perform(post("/projects/2/subprojects/create")
                .param("subprojectName", "Kwan")
                .param("subprojectDescription", "hckjsgfhw"))
                .andExpect(status().isOk())
                .andExpect(view().name("createSubproject"))
                .andExpect(model().attributeExists("project"))
                .andExpect(model().attribute("error", "Name must not be blank"));

    }
}