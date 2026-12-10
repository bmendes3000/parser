package com.ef.infrastructure.config;

import java.util.List;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemStreamReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.ef.adapters.in.batch.AccessLogFileReader;
import com.ef.domain.format.FilterParamsFormat;
import com.ef.domain.model.AccessDetailLog;
import com.ef.domain.model.BlockedAddress;
import com.ef.domain.model.FilterParams;
import com.ef.domain.ports.in.AccessFilterUseCase;

/**
 * The {@code loadParseJob} job, as Java config (Spring Batch 6).
 *
 * <p>Structure preserved from the original {@code parser-job.xml}:</p>
 * <ul>
 *   <li>step {@code stepParserFileLog} (chunk 5000): reads the access log
 *       file, parses each line, saves it in {@code TbAccessAddress};</li>
 *   <li>step {@code stepBlockAccessThreft} (chunk 3): finds the addresses
 *       whose access count exceeds the threshold in the window, stamps the
 *       block and saves it in {@code TbBlockedAddress}.</li>
 * </ul>
 * <p>The original job had no {@code RunIdIncrementer}: re-running with the
 * same parameters still fails with {@code JobInstanceAlreadyCompleteException}.
 * That behaviour is kept on purpose.</p>
 */
@Configuration
public class BatchJobConfig {

	@Bean
	public Job loadParseJob(final JobRepository jobRepository,
			final Step stepParserFileLog, final Step stepBlockAccessThreft) {
		return new JobBuilder("loadParseJob", jobRepository)
				.start(stepParserFileLog)
				.next(stepBlockAccessThreft)
				.build();
	}

	@Bean
	public Step stepParserFileLog(final JobRepository jobRepository,
			final PlatformTransactionManager transactionManager,
			final ItemStreamReader<String> accessLogFileReader,
			final ItemProcessor<String, AccessDetailLog> accessLogLineProcessor,
			final ItemWriter<AccessDetailLog> accessLogWriter) {
		return new StepBuilder("stepParserFileLog", jobRepository)
				.<String, AccessDetailLog>chunk(5000, transactionManager)
				.reader(accessLogFileReader)
				.processor(accessLogLineProcessor)
				.writer(accessLogWriter)
				.build();
	}

	@Bean
	public Step stepBlockAccessThreft(final JobRepository jobRepository,
			final PlatformTransactionManager transactionManager,
			final ListItemReader<BlockedAddress> blockedAddressReader,
			final ItemProcessor<BlockedAddress, BlockedAddress> blockedAddressProcessor,
			final ItemWriter<BlockedAddress> blockedAddressWriter) {
		return new StepBuilder("stepBlockAccessThreft", jobRepository)
				.<BlockedAddress, BlockedAddress>chunk(3, transactionManager)
				.reader(blockedAddressReader)
				.processor(blockedAddressProcessor)
				.writer(blockedAddressWriter)
				.build();
	}

	/**
	 * Step-scoped file reader: the log path comes from the
	 * {@code accesslog} job parameter.
	 */
	@Bean
	@StepScope
	public AccessLogFileReader accessLogFileReader(
			@Value("#{jobParameters['accesslog']}") final String accessLog) {
		return new AccessLogFileReader(accessLog);
	}

	/**
	 * Step-scoped reader for the block step: loads, once per step, every
	 * address to block for the job parameters.
	 *
	 * <p>Fix vs. the original {@code ItemReaderBlockAccessThreft}: its
	 * {@code read()} used {@code control < addresses.size() - 1}, so the
	 * last address of the list was never returned (and never blocked).
	 * {@link ListItemReader} returns every item.</p>
	 */
	@Bean
	@StepScope
	public ListItemReader<BlockedAddress> blockedAddressReader(
			final AccessFilterUseCase accessFilter,
			@Value("#{jobParameters['startDate']}") final String startDate,
			@Value("#{jobParameters['duration']}") final String duration,
			@Value("#{jobParameters['threshold']}") final String threshold) {
		FilterParams params = FilterParamsFormat.parse(startDate, Integer.parseInt(threshold), duration);
		List<BlockedAddress> addresses = accessFilter.findByParams(params);
		return new ListItemReader<>(addresses);
	}

}
