package com.ef.adapters.in.cli;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.stereotype.Component;

import com.ef.domain.format.FilterParamsFormat;
import com.ef.domain.model.ParserArguments;

/**
 * Launches the {@code loadParseJob} job from the command line.
 *
 * <p>Flow preserved from the original {@code Parser} main class: validate
 * the arguments, build the job parameters from them, launch the job and log
 * the execution status. The automatic job launch of Spring Boot is disabled
 * ({@code spring.batch.job.enabled=false}) so the job only runs here, after
 * validation.</p>
 *
 * <p>Exit codes (the original always exited {@code 0}, even on validation
 * errors): {@code 0} when the job completes, {@code 1} on validation errors,
 * launch errors or a non-completed job. The JVM exit itself happens in
 * {@code ParserApplication.main} via {@code SpringApplication.exit}, so this
 * runner never calls {@code System.exit} and stays testable.</p>
 */
@Component
public class ParserJobRunner implements ApplicationRunner, ExitCodeGenerator {

	private static final Logger log = LoggerFactory.getLogger(ParserJobRunner.class);

	private final JobLauncher launcher;

	private final Job loadParseJob;

	private int exitCode;

	public ParserJobRunner(final JobLauncher launcher, final Job loadParseJob) {
		this.launcher = launcher;
		this.loadParseJob = loadParseJob;
	}

	@Override
	public void run(final ApplicationArguments args) {
		try {
			ParserArguments parsed = CommandLineArguments.parse(args.getSourceArgs());

			JobParameters params = new JobParametersBuilder()
					.addString("accesslog", parsed.accessLog())
					.addString("startDate", parsed.startDate().format(FilterParamsFormat.DT_FORMAT))
					.addString("duration", parsed.duration().getCode())
					.addString("threshold", String.valueOf(parsed.threshold()))
					.toJobParameters();

			JobExecution exec = launcher.run(loadParseJob, params);
			log.info("The application finished with successful, status code [{}]", exec.getStatus());
			exitCode = (exec.getStatus() == BatchStatus.COMPLETED) ? 0 : 1;
		} catch (InvalidArgumentsException e) {
			for (String error : e.getErrors()) {
				log.error("Error on start the application: {}", error);
			}
			log.error("The application will be stopped");
			exitCode = 1;
		} catch (JobExecutionAlreadyRunningException | JobRestartException
				| JobInstanceAlreadyCompleteException | InvalidJobParametersException e) {
			log.error("Application execution error", e);
			exitCode = 1;
		} catch (Exception e) {
			log.error("Fatal error in application execution", e);
			exitCode = 1;
		}
	}

	@Override
	public int getExitCode() {
		return exitCode;
	}

}
