package dk.ek.smartprojectplanner.repository;


import dk.ek.smartprojectplanner.model.Subproject;
import dk.ek.smartprojectplanner.rowMapper.SubprojectRowMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SubprojectRepository {
    private final JdbcTemplate jdbcTemplate;

    public SubprojectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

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

    public Subproject findSubprojectById(int subprojectId) {
        String sql = "SELECT * FROM subproject WHERE subproject_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new SubprojectRowMapper(), subprojectId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public boolean deleteSubproject(int subprojectId) {
        return jdbcTemplate.update(
                "DELETE FROM subproject WHERE subproject_id = ?",
                subprojectId
        ) > 0;
    }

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
