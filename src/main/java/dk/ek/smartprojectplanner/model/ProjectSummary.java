package dk.ek.smartprojectplanner.model;

public class ProjectSummary {

    private final Project project;
    private final double totalHours;
    private final double remainingHours;
    private final int taskCount;
    private final int workingDaysUntilDeadline;
    private final double hoursPerWorkingDay;
    private final ProjectRisk risk;

    public ProjectSummary(Project project,
                          double totalHours,
                          double remainingHours,
                          int taskCount,
                          int workingDaysUntilDeadline,
                          double hoursPerWorkingDay,
                          ProjectRisk risk) {
        this.project = project;
        this.totalHours = totalHours;
        this.remainingHours = remainingHours;
        this.taskCount = taskCount;
        this.workingDaysUntilDeadline = workingDaysUntilDeadline;
        this.hoursPerWorkingDay = hoursPerWorkingDay;
        this.risk = risk;
    }

    public Project getProject() {
        return project;
    }

    public double getTotalHours() {
        return totalHours;
    }

    public double getRemainingHours() {
        return remainingHours;
    }

    public int getTaskCount() {
        return taskCount;
    }

    public int getWorkingDaysUntilDeadline() {
        return workingDaysUntilDeadline;
    }

    public double getHoursPerWorkingDay() {
        return hoursPerWorkingDay;
    }

    public ProjectRisk getRisk() {
        return risk;
    }
}