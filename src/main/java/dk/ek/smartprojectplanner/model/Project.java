package dk.ek.smartprojectplanner.model;

import java.time.LocalDate;

public class Project {

    private int projectId;
    private int officeId;
    private String officeName;
    private String projectName;
    private String projectDescription;
    private LocalDate projectStartDate;
    private LocalDate projectDeadline;

//No-argument constructor
   //Used by Spring when it creates a Project object through @ModelAttribute.
    public Project() {
    }

    public Project(int projectId, int officeId, String officeName, String projectName,
                   String projectDescription, LocalDate projectStartDate, LocalDate projectDeadline){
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
