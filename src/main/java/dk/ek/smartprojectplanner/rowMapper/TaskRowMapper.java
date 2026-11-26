package dk.ek.smartprojectplanner.rowMapper;

import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.model.TaskPriority;
import dk.ek.smartprojectplanner.model.TaskStatus;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TaskRowMapper implements RowMapper<Task> {

    @Override
    public Task mapRow(ResultSet rs, int rowNum) throws SQLException {
        Date startDate = rs.getDate("task_start_date");
        Date dueDate = rs.getDate("task_due_date");
        return new Task(
                rs.getInt("task_id"),
                rs.getInt("subproject_id"),
                rs.getObject("employee_id", Integer.class),
                rs.getString("task_name"),
                TaskStatus.valueOf(rs.getString("task_status")),
                TaskPriority.valueOf(rs.getString("task_priority")),
                rs.getString("task_description"),
                rs.getInt("task_estimated_hours"),
                startDate == null ? null : startDate.toLocalDate(),
                startDate == null ? null : dueDate.toLocalDate()
        );
    }
}