package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.ProjectSummary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    public double totalEstimatedHours (List<ProjectSummary>summaries){


        return 0;
    }

    public double totalHoursPerWorkingDay(List<ProjectSummary> summaries){

        return 0;
    }

    public int projectAtRisk (List<ProjectSummary> summaries){


        return 0;
    }

}
