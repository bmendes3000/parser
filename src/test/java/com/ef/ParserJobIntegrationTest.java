package com.ef;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * End-to-end test of the {@code loadParseJob} job against an H2 database:
 * the sample log is parsed into {@code TbAccessAddress} and the offending
 * address is blocked in {@code TbBlockedAddress}.
 *
 * <p>Sample log (window 2017-01-01 13:00–14:00, threshold 2):</p>
 * <ul>
 *   <li>192.168.1.10 — 3 accesses in the window, must be blocked;</li>
 *   <li>192.168.1.20 — 1 access, must not be blocked;</li>
 *   <li>192.168.1.30 — 1 access in the window (the other is at 15:00),
 *       must not be blocked.</li>
 * </ul>
 */
@SpringBootTest
@SpringBatchTest
@ActiveProfiles("test")
class ParserJobIntegrationTest {

	@Autowired
	private JobLauncherTestUtils jobLauncherTestUtils;

	@Autowired
	private Job loadParseJob;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void jobParsesLogAndBlocksOffendingAddresses() throws Exception {
		jobLauncherTestUtils.setJob(loadParseJob);
		String logPath = new ClassPathResource("accesslog-sample.log").getFile().getAbsolutePath();
		JobParameters params = new JobParametersBuilder()
				.addString("accesslog", logPath)
				.addString("startDate", "2017-01-01.13:00:00")
				.addString("duration", "hourly")
				.addString("threshold", "2")
				.toJobParameters();

		JobExecution execution = jobLauncherTestUtils.launchJob(params);

		assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
		assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM TbAccessAddress", Long.class))
				.isEqualTo(6L);

		List<Map<String, Object>> blocked =
				jdbc.queryForList("SELECT addressIp, threshold, description FROM TbBlockedAddress");
		assertThat(blocked).hasSize(1);
		assertThat(blocked.get(0).get("addressIp")).isEqualTo("192.168.1.10");
		// The stored threshold is the access count found by the query (3),
		// while the message uses the job parameter (2), as in the original.
		assertThat(((Number) blocked.get(0).get("threshold")).intValue()).isEqualTo(3);
		assertThat(blocked.get(0).get("description")).isEqualTo(
				"Ip address: 192.168.1.10 blocked for exceeding the limit of 2 hourly accesses");
	}

}
