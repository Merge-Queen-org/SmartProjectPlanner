package dk.ek.smartprojectplanner.controller;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.service.ProjectService;
import dk.ek.smartprojectplanner.service.SubprojectService;
import dk.ek.smartprojectplanner.service.TaskService;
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

// starter kun controlleren

@WebMvcTest(SubprojectController.class)
class SubprojectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private SubprojectService subprojectService;

    @MockitoBean
    private TaskService taskService;

    // viser formularen til nyt delprojekt
    @Test
    void createSubprojects() throws Exception {
        when(projectService.getProjectById(2)).thenReturn(new Project());

        mockMvc.perform(get("/projects/2/subprojects/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("createSubproject"))
                .andExpect(model().attributeExists("project"));
    }

    // gemmer delprojektet og går tilbage til listen
    @Test
    void createSubproject() throws Exception {

                mockMvc.perform(post("/projects/2/subprojects/create")
                                .param("subprojectName", "Kwan")
                                .param("subprojectDescription", "Tool for managing resources"))

                        .andExpect(status().is3xxRedirection())
                        .andExpect(redirectedUrl("/projects/2/subprojects/all"));

        verify(subprojectService).saveNewSubproject(eq(2), any(Subproject.class));
    }

    // går til projekter hvis projektet ikke findes
    @Test
    void createSubprojects_redirectsWhenProjectNotFound() throws Exception {
    when(projectService.getProjectById(99)).thenReturn(null);
        mockMvc.perform(get("/projects/99/subprojects/create")
                        .param("subprojectName", "Kwan")
                        .param("subprojectDescription", "Tool for managing resources"))

                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"));
    }

    // viser formularen igen med fejlbesked
    @Test
    void createSubproject_exceptionHandler() throws Exception {
            doThrow(new IllegalArgumentException("Name must not be blank"))
                    .when(subprojectService).saveNewSubproject(eq(2), any(Subproject.class));
        when(projectService.getProjectById(2)).thenReturn(new Project());

        mockMvc.perform(post("/projects/2/subprojects/create")
                .param("subprojectName", "Kwan")
                .param("subprojectDescription", "Tool for managing resources"))
                .andExpect(status().isOk())
                .andExpect(view().name("createSubproject"))
                .andExpect(model().attributeExists("project"))
                .andExpect(model().attribute("error", "Name must not be blank"));

    }

    // viser formularen igen når navnet er tomt, og gemmer ikke
    @Test
    void createSubproject_blankNameAndNotSave() throws Exception {
        when(projectService.getProjectById(2)).thenReturn(new Project());

        mockMvc.perform(post("/projects/2/subprojects/create")
                        .param("subprojectName", "   ")
                        .param("subprojectDescription", "beskrivelse"))
                .andExpect(status().isOk())
                .andExpect(view().name("createSubproject"))
                .andExpect(model().attributeHasFieldErrors("subproject", "subprojectName"))
                .andExpect(model().attributeExists("project"));

        verify(subprojectService, never()).saveNewSubproject(anyInt(), any(Subproject.class));
    }

    // viser formularen igen når navnet er længere end 100 tegn
    @Test
    void createSubproject_nameTooLongAndNotSave() throws Exception {
        when(projectService.getProjectById(2)).thenReturn(new Project());

        mockMvc.perform(post("/projects/2/subprojects/create")
                        .param("subprojectName", "a".repeat(101))
                        .param("subprojectDescription", "beskrivelse"))
                .andExpect(status().isOk())
                .andExpect(view().name("createSubproject"))
                .andExpect(model().attributeHasFieldErrors("subproject", "subprojectName"));

        verify(subprojectService, never()).saveNewSubproject(anyInt(), any(Subproject.class));
    }

    // viser edit-siden igen når navnet er tomt, og opdaterer ikke
    @Test
    void updateSubproject_blankNameAndNotUpdate() throws Exception {
        when(subprojectService.findSubprojectById(5)).thenReturn(new Subproject(5, 2, "Gammelt navn", "beskrivelse"));
        when(projectService.getProjectById(2)).thenReturn(new Project());

        mockMvc.perform(post("/subprojects/5/update")
                        .param("subprojectName", "")
                        .param("subprojectDescription", "beskrivelse"))
                .andExpect(status().isOk())
                .andExpect(view().name("editSubproject"))
                .andExpect(model().attributeHasFieldErrors("subproject", "subprojectName"))
                .andExpect(model().attributeExists("project"));

        verify(subprojectService, never()).updateSubproject(anyInt(), any(Subproject.class));
    }
}
