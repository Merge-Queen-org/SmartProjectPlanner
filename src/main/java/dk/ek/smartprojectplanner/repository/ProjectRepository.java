package dk.ek.smartprojectplanner.repository;

import dk.ek.smartprojectplanner.model.Office;
import dk.ek.smartprojectplanner.model.Project;
import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.model.Task;
import dk.ek.smartprojectplanner.rowMapper.OfficeRowMapper;
import dk.ek.smartprojectplanner.rowMapper.ProjectRowMapper;
import dk.ek.smartprojectplanner.rowMapper.SubprojectRowMapper;
import dk.ek.smartprojectplanner.rowMapper.TaskRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository class responsible for handling database operations related to projects.
 * It uses JdbcTemplate to execute SQL queries and update records in the database.
 */
@Repository
public class ProjectRepository {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Constructs a ProjectRepository with the required JdbcTemplate.
     * @param jdbcTemplate used to execute SQL queries and update database records
     */
    public ProjectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Retrieves all projects from the database, including their office names.
     * The projects are ordered by project ID.
     * @return a list of all projects
     */
    // User story 2: See all projects
    public List<Project> findAllProjects() {
        String sql = """
        SELECT p.*, o.office_name
        FROM project p
        JOIN office o ON p.office_id = o.office_id
        ORDER BY p.project_id
        """;

        return jdbcTemplate.query(sql, new ProjectRowMapper());
    }

    /**
     * Retrieves all tasks belonging to a specific project.
     * The tasks are found by joining the task and subproject tables.
     */
    public List<Task> findTasksByProjectId(int projectId) {
        String sql = """
        SELECT t.*
        FROM task t
        JOIN subproject s ON t.subproject_id = s.subproject_id
        WHERE s.project_id = ?
        """;

        return jdbcTemplate.query(
                sql,
                new TaskRowMapper(),
                projectId
        );
    }

    /**
     * Retrieves all subprojects belonging to a specific project.
     * @param projectId the ID of the project
     * @return a list of subprojects belonging to the project
     */
    // User story: See all subprojects
    public List<Subproject> findSubprojectsByProjectId(int projectId) {
        String sql = "SELECT * FROM subproject WHERE project_id = ?";

        return jdbcTemplate.query(
                sql,
                new SubprojectRowMapper(),
                projectId
        );
    }

    /**
     * Deletes a project from the database using its ID.
     * @param projectId the ID of the project to delete
     */
    // User story: Delete project
    public void deleteProject(int projectId) {
        String sql = "DELETE FROM project WHERE project_id = ?";
        jdbcTemplate.update(sql, projectId);
    }

    /**
     * Finds a specific project by its ID, including its office name.
     */
    // Find one project by ID
    public Project findProjectByProjectId(int projectId) {

        String sql = """
        SELECT p.*, o.office_name
        FROM project p
        JOIN office o ON p.office_id = o.office_id
        WHERE p.project_id = ?
        """;

        List<Project> projects = jdbcTemplate.query(sql,
                new ProjectRowMapper(),
                projectId
        );
        return projects.isEmpty() ? null : projects.get(0);
    }

    /**
     * Updates an existing project's information in the database.
     */
    // User story: edit project
    public void editProject(int projectId, Project project) {

        String sql = """
        UPDATE project
        SET project_name = ?,
            project_description = ?,
            office_id = ?,
            project_start_date = ?,
            project_deadline = ?
        WHERE project_id = ?
        """;

        jdbcTemplate.update(
                sql,
                project.getProjectName(),
                project.getProjectDescription(),
                project.getOfficeId(),
                project.getProjectStartDate(),
                project.getProjectDeadline(),
                projectId
        );



    }

    /**
     * Retrieves all offices from the database.
     * The offices are ordered alphabetically by office name.
     *
     * @return a list of all offices
     */
    public List<Office> findAllOffices() {
        String sql = """
            SELECT office_id, office_name, office_country
            FROM office
            ORDER BY office_name
            """;

        return jdbcTemplate.query(sql, new OfficeRowMapper());
    }

    /**
     * Creates a new project in the database.
     * The project ID is generated automatically by MySQL if the column
     * is configured with AUTO_INCREMENT.
     *
     * @param project the project object containing the information to save
     */
    //we don't include project_id because MySQL generates it automatically
    // if the column is configured with AUTO_INCREMENT
    public void createProject(Project project) {
        //This inserts a new row into project table.
        String sql = """
            INSERT INTO project
            (office_id, project_name, project_description, project_start_date, project_deadline)
            VALUES (?, ?, ?, ?, ?)
            """;
        // we use jdbcTemplate.update(), you execute an SQL command that changes data in your database.
        jdbcTemplate.update(sql,
                project.getOfficeId(),
                project.getProjectName(),
                project.getProjectDescription(),
                project.getProjectStartDate(),
                project.getProjectDeadline()
        );
    }

    /*A placeholder is a question mark ? in a SQL statement.
     It represents a value that we will insert into the SQL query
     when it executes.
     We use placeholders with JdbcTemplate
     to pass values safely to our database.*/

}