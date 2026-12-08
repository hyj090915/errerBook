package com.errerbook.errerbookbackend.global.config;

import javax.sql.DataSource;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// local 프로필에서 사용자가 한 명도 없을 때만 예시 데이터를 넣는다.
@Slf4j
@Component
@Profile("local")
@RequiredArgsConstructor
public class SampleDataLoader implements ApplicationRunner {

	private final DataSource dataSource;
	private final JdbcTemplate jdbc;

	@Override
	public void run(ApplicationArguments args) {
		Integer users = jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
		if (users != null && users > 0) {
			return;
		}
		new ResourceDatabasePopulator(new ClassPathResource("db/sample/sample-data.sql")).execute(dataSource);
		log.info("로컬 예시 데이터를 넣었습니다.");
	}
}
