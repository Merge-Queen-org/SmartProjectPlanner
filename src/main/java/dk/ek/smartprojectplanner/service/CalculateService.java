package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.model.TaskStatus;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class CalculateService {

    private static final double MAX_HOURS_PER_DAY = 7.4;

    //Today count the deadline isn't
    public int workingDaysUntilDeadline(LocalDate today, LocalDate projectDeadline){
        int count = 0;
        LocalDate day= today;

        while (day.isBefore(projectDeadline)){
            DayOfWeek weekDay = day.getDayOfWeek();
            if (weekDay != DayOfWeek.SATURDAY && weekDay != DayOfWeek.SUNDAY){
                count++;
            }
            day = day.plusDays(1);
        }
        return count;
    }

    public double hoursPerWorkingDay(double hoursLeft, int workingDays){
    if ( workingDays == 0){
        return hoursLeft;
    }
        return hoursLeft/workingDays;
    }

    public boolean isAtRisk(double hoursPerWorkingDay){
            if ( hoursPerWorkingDay > MAX_HOURS_PER_DAY) {
                return true;
            } else {
                return false;
            }
    }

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

