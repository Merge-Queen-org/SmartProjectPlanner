package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.repository.SubprojectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SubprojectServiceTest {

    @Mock
    private SubprojectRepository subprojectRepository;

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private SubprojectService subprojectService;

    // sætter projekt id og gemmer delprojektet
    @Test
    void saveNewSubproject_setsProjectIdAndSavesSubproject() {
        Subproject subproject = new Subproject(1, 2, "Design", "Prototyping");

        subprojectService.saveNewSubproject(1, subproject);

        assertEquals(1, subproject.getProjectId());
        verify(subprojectRepository).saveNewSubproject(subproject);
    }

    // henter alle delprojekter for et projekt
    @Test
    void getSubprojects_returnSubproject() {
        Subproject subproject = new Subproject(1, 2, "Design", "Prototyping");
        List<Subproject> subprojects = List.of(subproject);
        when(projectService.getSubProjectsByProjectId(2)).thenReturn(subprojects);

        List<Subproject> result = subprojectService.getSubprojects(2);

        assertEquals(subprojects, result);
        verify(projectService).getSubProjectsByProjectId(2);
    }

    // tom liste hvis der ingen delprojekter er
    @Test
    void getSubproject_returnEmptySubproject() {
        List<Subproject> subprojects = List.of();
        when(projectService.getSubProjectsByProjectId(2)).thenReturn(subprojects);

        List<Subproject> result = subprojectService.getSubprojects(2);

        assertTrue(result.isEmpty());
        verify(projectService).getSubProjectsByProjectId(2);
    }

    // fejl hvis navnet er tomt
    @Test
    void saveNewSubproject_throwsWhenNameIsBlank() {
        Subproject subproject = new Subproject(1, 2, "  ", "Prototyping");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> subprojectService.saveNewSubproject(2, subproject));

        assertEquals("Name must not be blank", exception.getMessage());
        verify(subprojectRepository, never()).saveNewSubproject(any());
    }

    // fejl hvis navnet er null
    @Test
    void saveNewSubproject_throwsWhenNameIsNull() {
        Subproject subproject = new Subproject(1, 2, null, "Prototyping");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> subprojectService.saveNewSubproject(2, subproject));

        assertEquals("Name must not be blank", exception.getMessage());
        verify(subprojectRepository, never()).saveNewSubproject(any());
    }

    // fejl hvis navnet er over 100 tegn
    @Test
    void saveNewSubproject_throwsWhenNameLengthMoreThan100() {
        Subproject subproject = new Subproject(1, 2, "a".repeat(150),
                "Prototyping");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> subprojectService.saveNewSubproject(2, subproject));

        assertEquals("Name must be at most 100 characters", exception.getMessage());
        verify(subprojectRepository, never()).saveNewSubproject(any());
    }

    // tom beskrivelse er okay
    @Test
    void saveNewSubproject_allowsEmptyDescription() {
        Subproject subproject = new Subproject(1, 2, "Development", "");

        subprojectService.saveNewSubproject(2, subproject);

        verify(subprojectRepository).saveNewSubproject(subproject);
    }

    // fejl hvis beskrivelsen er over 1000 tegn
    @Test
    void saveNewSubproject_subProjectDesMoreThan1000(){
        Subproject subproject = new Subproject(1, 2, "Development","a".repeat(1050));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> subprojectService.saveNewSubproject(2,subproject));

        assertEquals("Description must not be more than 1000 characters", exception.getMessage());
        verify(subprojectRepository, never()).saveNewSubproject(any());
    }
}
