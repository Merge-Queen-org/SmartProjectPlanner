package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.ProjectRisk;
import dk.ek.smartprojectplanner.model.ProjectSummary;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DashboardServiceTest {


    @Test
    void totalEstimatedHours() {

        DashboardService dashboardService = new DashboardService();

        List<ProjectSummary> summaries = new ArrayList<>();

        summaries.add(new ProjectSummary(
                new Project(), 72, 56, 5, 10, 5.6,
                ProjectRisk.ON_TRACK));

        summaries.add(new ProjectSummary(
                new Project(), 88, 66, 5, 5, 13.2,
                ProjectRisk.AT_RISK));

        summaries.add(new ProjectSummary(
                new Project(), 40, 40, 2, 20, 2.0,
                ProjectRisk.ON_TRACK));

        double result = dashboardService.totalEstimatedHours(summaries);

        assertEquals(200.0, result);
    }

    @Test
    void totalHoursPerWorkingDay() {

        DashboardService dashboardService = new DashboardService();

        List<ProjectSummary> summaries = new ArrayList<>();

        summaries.add(new ProjectSummary(
                new Project(), 72, 56, 5, 10, 5.6,
                ProjectRisk.ON_TRACK));

        summaries.add(new ProjectSummary(
                new Project(), 88, 66, 5, 5, 13.2,
                ProjectRisk.AT_RISK));

        summaries.add(new ProjectSummary(
                new Project(), 40, 40, 2, 20, 2.0,
                ProjectRisk.ON_TRACK));

        double result = dashboardService.totalHoursPerWorkingDay(summaries);

        assertEquals(20.8, result, 0.001);
    }

    @Test
    void projectAtRisk() {


        DashboardService dashboardService = new DashboardService();

        List<ProjectSummary> summaries = new ArrayList<>();

        summaries.add(new ProjectSummary(
                new Project(), 72, 56, 5, 10, 5.6,
                ProjectRisk.ON_TRACK));

        summaries.add(new ProjectSummary(
                new Project(), 88, 66, 5, 5, 13.2,
                ProjectRisk.AT_RISK));

        summaries.add(new ProjectSummary(
                new Project(), 40, 40, 2, 20, 2.0,
                ProjectRisk.ON_TRACK));

        int result = dashboardService.projectAtRisk(summaries);

        assertEquals(1, result);
    }

}

