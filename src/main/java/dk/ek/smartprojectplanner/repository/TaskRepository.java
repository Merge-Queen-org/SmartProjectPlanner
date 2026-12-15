package dk.ek.smartprojectplanner.repository;

import dk.ek.smartprojectplanner.model.Employee;
import dk.ek.smartprojectplanner.model.Subtask;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.rowMapper.EmployeeRowMapper;
import dk.ek.smartprojectplanner.rowMapper.SubtaskRowMapper;
import dk.ek.smartprojectplanner.rowMapper.TaskRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;

import java.util.List;

@Repository
public class TaskRepository {

    private final JdbcTemplate jdbcTemplate;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // User story 5: Opret opgave
    public void createTask(Task task) {
        // gem ny opgave
        String sql = "INSERT INTO task (subproject_id, employee_id, task_name, task_status, task_priority, " +
                "task_description, task_estimated_hours, task_start_date, task_due_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                task.getSubprojectId(),
                task.getEmployeeId() == 0 ? null : task.getEmployeeId(),
                task.getTaskName(),
                task.getTaskStatus().name(),
                task.getPriority().name(),
                task.getTaskDescription(),
                task.getTaskEstimatedHours(),
                task.getTaskStartDate(),
                task.getTaskDueDate());
    }

    // henter en task ud fra id
    public Task findTaskById(int taskId) {
        String sql = "SELECT * FROM task WHERE task_id = ?";
        return jdbcTemplate.queryForObject(sql, new TaskRowMapper(), taskId);
    }

    // gemmer ændringerne
    public void updateTask(Task task) {
        String sql = "UPDATE task SET employee_id = ?, task_name = ?, task_status = ?, task_priority = ?, task_description = ?, task_estimated_hours = ?, " +
                "task_start_date = ?, task_due_date = ? WHERE task_id = ?";
        jdbcTemplate.update(sql, task.getEmployeeId() == 0 ? null : task.getEmployeeId(),
                task.getTaskName(), task.getTaskStatus().name(), task.getPriority().name(),
                task.getTaskDescription(), task.getTaskEstimatedHours(), task.getTaskStartDate(), task.getTaskDueDate(), task.getTaskId());
    }

    // henter alle medarbejdere til assignee-dropdown
    public List<Employee> findAllEmployees() {
        return jdbcTemplate.query("SELECT * FROM employee ORDER BY employee_name", new EmployeeRowMapper());
    }

    // finder medarbejder ud fra navn, ellers oprettes en ny
    public int findOrCreateEmployee(String name) {
        List<Integer> ids = jdbcTemplate.queryForList(
                "SELECT employee_id FROM employee WHERE LOWER(employee_name) = LOWER(?)", Integer.class, name);
        if (!ids.isEmpty()) {
            return ids.get(0);
        }
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO employee (employee_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            return ps;
        }, keyHolder);
        // hent det nye id fra databasen
        Number key = keyHolder.getKey();
        // hent det nye id fra databasen
        if (key == null) {
            // tjek om databasen gav et id tilbage
            throw new IllegalStateException("Kunne ikke hente id på opgaven");
            // giv en tydelig fejl i stedet for crash
        }
        return key.intValue();
        // returnér id'et som tal
    }

    // gemmer en ny subtask under en task
    public void createSubtask(Subtask subtask) {
        String sql = "INSERT INTO subtask (task_id, subtask_name) VALUES (?, ?)";
        jdbcTemplate.update(sql, subtask.getTaskId(), subtask.getSubtaskName());
    }

    // henter alle tasks for et subprojekt
    public List<Task> findTasksBySubprojectId(int subprojectId) {
        String sql = "SELECT * FROM task WHERE subproject_id = ?";
        return jdbcTemplate.query(sql, new TaskRowMapper(), subprojectId);
    }

    // henter navnet på en medarbejder ud fra id
    public String findEmployeeName(int employeeId) {
        String sql = "SELECT employee_name FROM employee WHERE employee_id = ?";
        List<String> names = jdbcTemplate.queryForList(sql, String.class, employeeId);
        return names.isEmpty() ? "" : names.get(0);
    }

    // henter alle subtasks til et subprojekt
    public List<Subtask> findSubtasksBySubprojectId(int subprojectId) {
        String sql = "SELECT s.* FROM subtask s JOIN task t ON s.task_id = t.task_id WHERE t.subproject_id = ?";
        return jdbcTemplate.query(sql, new SubtaskRowMapper(), subprojectId);
    }

    // sletter en subtask
    public void deleteSubtask(int subtaskId) {
        jdbcTemplate.update("DELETE FROM subtask WHERE subtask_id = ?", subtaskId);
    }

}
