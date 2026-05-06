package com.example.notificationsystem.adapter.persistence.jpa;

import com.example.notificationsystem.application.domain.model.CategoryOption;
import com.example.notificationsystem.application.port.CategoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("dev")
public class JpaCategoryRepository implements CategoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public JpaCategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<CategoryOption> findAll() {
        return jdbcTemplate.query("select code, name from categories order by name",
                (rs, rowNum) -> new CategoryOption(rs.getString("code"), rs.getString("name")));
    }
}
