package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.ProjectRisk;
import dk.ek.smartprojectplanner.model.ProjectSummary;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * Service for calculating dashboard information.
 */
@Service
public class DashboardService {

    /**
     * Calculates the total estimated hours for all projects.
     * @param summaries list of project summaries
     * @return total estimated hours
     */
    public double totalEstimatedHours(List<ProjectSummary> summaries) {

        double total = 0;

        for (ProjectSummary summary : summaries) {
            total += summary.getTotalHours();
        }

        return total;
    }
    /**
     * Calculates the total hours needed per working day for all projects.
     * @param summaries list of project summaries
     * @return total hours per working day
     */
    public double totalHoursPerWorkingDay(List<ProjectSummary> summaries) {
        double total = 0;
        for (ProjectSummary summary : summaries) {
            total += summary.getHoursPerWorkingDay();
        }

        return total;
    }

    /**
     * Counts how many projects are at risk.
     * @param summaries list of project summaries
     * @return number of projects at risk
     */
    public int projectAtRisk(List<ProjectSummary> summaries) {
        int count = 0;
        for (ProjectSummary summary : summaries) {
            if (summary.getRisk() == ProjectRisk.AT_RISK) {
                count++;
            }
        }
        return count;
    }

}
