package dk.ek.smartprojectplanner.repository;


import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.rowMapper.SubprojectRowMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
/**
 * Repository class responsible for handling database operations related to subprojects.
 * It uses JdbcTemplate to execute SQL queries and update records in the database.
 */
@Repository
public class SubprojectRepository {
    private final JdbcTemplate jdbcTemplate;
    /**
     * Constructs a SubprojectRepository with the required JdbcTemplate.
     * @param jdbcTemplate used to execute SQL queries and update database records
     */

    public SubprojectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Saves a new subproject in the database.
     * If the associated project does not exist, an IllegalArgumentException is thrown.
     * @param subproject the subproject object containing the information to save
     * @throws IllegalArgumentException if the associated project does not exist
     */
    public void saveNewSubproject(Subproject subproject) {
        String sql = "INSERT INTO subproject(project_id,subproject_name,subproject_description) VALUES (?,?,?)";
        try {
            jdbcTemplate.update(sql, subproject.getProjectId(),
                    subproject.getSubprojectName(),
                    subproject.getSubprojectDescription()
            );
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Project does not exist", e);
        }
    }
    /**
     * Finds a subproject in the database using its ID.
     * @param subprojectId the ID of the subproject to find
     * @return the subproject if found, or null if no subproject exists with the given ID
     */
    public Subproject findSubprojectById(int subprojectId) {
        String sql = "SELECT * FROM subproject WHERE subproject_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new SubprojectRowMapper(), subprojectId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
    /**
     * Deletes a subproject from the database using its ID.
     */
    public boolean deleteSubproject(int subprojectId) {
        return jdbcTemplate.update(
                "DELETE FROM subproject WHERE subproject_id = ?",
                subprojectId
        ) > 0;
    }
    /**
     * Updates the name and description of an existing subproject.
     */
    public boolean updateSubproject(int subprojectId, Subproject subproject) {

        String sql = """
                UPDATE subproject
                SET subproject_name = ?,
                    subproject_description = ?
                WHERE subproject_id = ?
                """;

        return jdbcTemplate.update(
                sql,
                subproject.getSubprojectName(),
                subproject.getSubprojectDescription(),
                subprojectId) > 0;
    }
}
