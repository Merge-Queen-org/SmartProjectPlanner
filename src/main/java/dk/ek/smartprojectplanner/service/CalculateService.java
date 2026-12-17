package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.model.TaskStatus;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * Service class responsible for calculating working days,
 * remaining working hours and project risk based on task estimates.
 */
@Service
public class CalculateService {

    private static final double MAX_HOURS_PER_DAY = 7.4;
    /**
     * Calculates the number of working days (Monday to Friday)
     * from today until the project deadline.
     * The deadline date itself is not included.
     * @param today the current date
     * @param projectDeadline the project's deadline
     * @return the number of working days until the deadline
     */
    public int workingDaysUntilDeadline(LocalDate today, LocalDate projectDeadline) {
        int count = 0;
        LocalDate day = today;

        while (day.isBefore(projectDeadline)) {
            DayOfWeek weekDay = day.getDayOfWeek();
            if (weekDay != DayOfWeek.SATURDAY && weekDay != DayOfWeek.SUNDAY) {
                count++;
            }
            day = day.plusDays(1);
        }
        return count;
    }

    /**
     * Calculates the number of hours that should be worked per working day.
     * @param hoursLeft the remaining hours to be worked
     * @param workingDays the number of working days available
     * @return the hours to be worked per working day
     */
    public double hoursPerWorkingDay(double hoursLeft, int workingDays) {
        if (workingDays == 0) {
            return hoursLeft;
        }
        return hoursLeft / workingDays;
    }
    /**
     * Checks if a project needs more than 7.4 hours of work per day.
     * @param hoursPerWorkingDay required hours per day
     * @return true if the project is at risk
     */
    public boolean isAtRisk(double hoursPerWorkingDay) {
        return hoursPerWorkingDay > MAX_HOURS_PER_DAY;
    }

    /**
     * Calculates the remaining hours for unfinished tasks.
     * @param tasks list of tasks
     * @return total remaining hours
     */
    public int hoursLeft(List<Task> tasks) {
        int hours = 0;
        for (Task task : tasks) {
            if (task.getTaskStatus() != TaskStatus.DONE && task.getTaskStatus() != TaskStatus.CANCELLED) {
                hours += task.getTaskEstimatedHours();
            }
        }
        return hours;
    }
}

