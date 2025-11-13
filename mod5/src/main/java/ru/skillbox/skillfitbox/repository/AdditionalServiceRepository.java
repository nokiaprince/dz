package ru.skillbox.skillfitbox.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.skillbox.skillfitbox.entity.AdditionalService;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AdditionalServiceRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<AdditionalService> serviceRowMapper = (rs, rowNum) -> {
        AdditionalService additionalService = new AdditionalService();
        additionalService.setId(rs.getString("id"));
        additionalService.setName(rs.getString("name"));
        // price is NOT NULL with default 0 per migration
        additionalService.setPrice(rs.getInt("price"));
        additionalService.setCreatedDatetime(rs.getObject("created_datetime", LocalDateTime.class));
        additionalService.setUpdatedDatetime(rs.getObject("updated_datetime", LocalDateTime.class));
        return additionalService;
    };

    public AdditionalService findById(String id) {
        String sql = "SELECT id, name, price, created_datetime, updated_datetime FROM services WHERE id = ?";
        List<AdditionalService> list = jdbcTemplate.query(sql, serviceRowMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<AdditionalService> findAll() {
        String sql = "SELECT id, name, price, created_datetime, updated_datetime FROM services ORDER BY name";
        return jdbcTemplate.query(sql, serviceRowMapper);
    }

    public void addServiceToClient(UUID clientId, String serviceId) {
        String sql = "INSERT INTO client_services (client_id, service_id) VALUES (?, ?) ON CONFLICT (client_id, service_id) DO NOTHING";
        jdbcTemplate.update(sql, clientId, serviceId);
    }

    public List<String> findClientNamesByServiceId(String serviceId) {
        String sql = "SELECT CONCAT(c.surname, ' ', c.name, ' ', COALESCE(c.patronymic, '')) as client_name " +
                "FROM clients c " +
                "INNER JOIN client_services cs ON c.id = cs.client_id " +
                "WHERE cs.service_id = ? ORDER BY client_name";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("client_name"), serviceId);
    }
}
