package dk.ek.smartprojectplanner.service;

import dk.ek.smartprojectplanner.model.Task;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CalculateServiceTest {
    CalculateService calculateService = new CalculateService();

    @Test
    void workingDaysUntilDeadline() {
        //Arrange
        LocalDate today = LocalDate.of(2026, 11, 25);
        LocalDate deadline = LocalDate.of(2026, 12, 1);

        //Act
        int result = calculateService.workingDaysUntilDeadline(today, deadline);

        //Assert
        assertEquals(4, result);
    }

    @Test
    void hoursPerWorkingDay() {

    }

    @Test
    void isAtRisk_underRisk() {
        double hoursPerWorkingDay = 5.4;

        boolean result = calculateService.isAtRisk(hoursPerWorkingDay);

        assertFalse(result);

    }

    @Test
    void isAtRisk_overRisk() {
        double hoursPerWorkingDay = 9.4;

        boolean result = calculateService.isAtRisk(hoursPerWorkingDay);

        assertTrue(result);
    }

    @Test
    void hoursLeft() {
    }
}