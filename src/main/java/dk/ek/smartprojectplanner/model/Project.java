package dk.ek.smartprojectplanner.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class Project {

    private int projectId;
    private int officeId;
    private String officeName;
    @NotBlank(message = "Project name is required") // defines the validation rule.
    @Size(max = 100, message = "Project name cannot exceed 100 characters")
    private String projectName;
    @Size(max = 500)
    private String projectDescription;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @NotNull(message = "Start date is required")
    private LocalDate projectStartDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @NotNull(message = "Deadline is required")
    private LocalDate projectDeadline;

    //No-argument constructor
    //Used by Spring when it creates a Project object through @ModelAttribute.
    public Project() {
    }

    public Project(int projectId, int officeId, String officeName, String projectName,
                   String projectDescription, LocalDate projectStartDate, LocalDate projectDeadline) {
        this.projectId = projectId;
        this.officeId = officeId;
        this.officeName = officeName;
        this.projectName = projectName;
        this.projectDescription = projectDescription;
        this.projectStartDate = projectStartDate;
        this.projectDeadline = projectDeadline;
    }

    public String getProjectName() {
        return projectName;
    }

    public int getProjectId() {
        return projectId;
    }

    public int getOfficeId() {
        return officeId;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public LocalDate getProjectStartDate() {
        return projectStartDate;
    }

    public LocalDate getProjectDeadline() {
        return projectDeadline;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public void setProjectDeadline(LocalDate projectDeadline) {
        this.projectDeadline = projectDeadline;
    }

    public void setProjectStartDate(LocalDate projectStartDate) {
        this.projectStartDate = projectStartDate;
    }

    public void setOfficeId(int officeId) {
        this.officeId = officeId;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public String getOfficeName() {
        return officeName;
    }

    public void setOfficeName(String officeName) {
        this.officeName = officeName;
    }


}