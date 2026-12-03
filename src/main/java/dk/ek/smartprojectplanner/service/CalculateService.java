package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.model.TaskStatus;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class CalculateService {

    // højeste antal timer pr. arbejdsdag før projektet er i risiko
    private static final double MAX_HOURS_PER_DAY = 7.4;

    // tæller arbejdsdage (man-fre) fra i dag til deadline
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

    // regner ud hvor mange timer der skal bruges pr. arbejdsdag
    public double hoursPerWorkingDay(double hoursLeft, int workingDays){
    if ( workingDays == 0){
        return hoursLeft;
    }
        return hoursLeft/workingDays;
    }

    // tjekker om der skal bruges for mange timer pr. dag
    public boolean isAtRisk(double hoursPerWorkingDay){
            if ( hoursPerWorkingDay > MAX_HOURS_PER_DAY) {
                return true;
            } else {
                return false;
            }
    }

    // lægger timer sammen for tasks der ikke er færdige eller aflyst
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

