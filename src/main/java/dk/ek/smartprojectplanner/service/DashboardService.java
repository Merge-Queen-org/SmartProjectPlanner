package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.ProjectRisk;
import dk.ek.smartprojectplanner.model.ProjectSummary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    // Beregn det samlede estimerede antal timer på tværs af alle projekter

    public double totalEstimatedHours(List<ProjectSummary> summaries) {

        double total = 0;

        for (ProjectSummary summary : summaries) {
            total += summary.getTotalHours();
        }

        return total;
    }

    public double totalHoursPerWorkingDay(List<ProjectSummary> summaries) {
        double total = 0;
        for (ProjectSummary summary : summaries) {
            total += summary.getHoursPerWorkingDay();
        }

        return total;
    }

    // tæller hvor mange projekter der er i risiko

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
