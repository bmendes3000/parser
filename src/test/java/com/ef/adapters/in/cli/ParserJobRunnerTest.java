package com.ef.adapters.in.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.DefaultApplicationArguments;

class ParserJobRunnerTest {

	@TempDir
	Path tempDir;

	private ParserJobRunner runner(final JobLauncher launcher, final Job job) {
		return new ParserJobRunner(launcher, job);
	}

	@Test
	void completedJobExitsZero() throws Exception {
		Path log = Files.createFile(tempDir.resolve("access.log"));
		JobLauncher launcher = mock(JobLauncher.class);
		Job job = mock(Job.class);
		JobExecution execution = mock(JobExecution.class);
		when(execution.getStatus()).thenReturn(BatchStatus.COMPLETED);
		when(launcher.run(any(Job.class), any())).thenReturn(execution);

		ParserJobRunner runner = runner(launcher, job);
		runner.run(new DefaultApplicationArguments(new String[] {
				"--accesslog=" + log,
				"--startDate=2017-01-01.13:00:00",
				"--duration=hourly",
				"--threshold=100" }));

		assertEquals(0, runner.getExitCode());
	}

	@Test
	void failedJobExitsOne() throws Exception {
		Path log = Files.createFile(tempDir.resolve("access.log"));
		JobLauncher launcher = mock(JobLauncher.class);
		Job job = mock(Job.class);
		JobExecution execution = mock(JobExecution.class);
		when(execution.getStatus()).thenReturn(BatchStatus.FAILED);
		when(launcher.run(any(Job.class), any())).thenReturn(execution);

		ParserJobRunner runner = runner(launcher, job);
		runner.run(new DefaultApplicationArguments(new String[] {
				"--accesslog=" + log,
				"--startDate=2017-01-01.13:00:00",
				"--duration=hourly",
				"--threshold=100" }));

		assertEquals(1, runner.getExitCode());
	}

	@Test
	void invalidArgumentsExitOneWithoutLaunching() {
		JobLauncher launcher = mock(JobLauncher.class);
		Job job = mock(Job.class);

		ParserJobRunner runner = runner(launcher, job);
		runner.run(new DefaultApplicationArguments(new String[] {
				"--accesslog=/tmp/does-not-exist-access.log",
				"--startDate=2017-01-01.13:00:00",
				"--duration=hourly",
				"--threshold=100" }));

		assertEquals(1, runner.getExitCode());
		verifyNoInteractions(launcher);
	}

}
