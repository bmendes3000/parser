package com.ef;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the parser batch application.
 *
 * <p>Run it with the job arguments, for example:</p>
 * <pre>java -jar target/parser-0.0.1-SNAPSHOT.jar --accesslog=/path/to/file --startDate=2017-01-01.13:00:00 --duration=hourly --threshold=100</pre>
 */
@SpringBootApplication
public class ParserApplication {

	public static void main(final String[] args) {
		System.exit(SpringApplication.exit(SpringApplication.run(ParserApplication.class, args)));
	}

}
