package com.ef.adapters.out.persistence;

import java.sql.Timestamp;
import java.sql.Types;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Repository;

import com.ef.domain.model.AccessDetailLog;
import com.ef.domain.ports.out.AccessLogRepositoryPort;

/**
 * JDBC adapter for {@code TbAccessAddress}.
 *
 * <p>SQL preserved from the original {@code FileLogQuery}, except for the
 * {@code DbParser.} schema prefix: the schema now comes from the JDBC URL,
 * so the database name is configurable. The {@code returnCode} column is
 * {@code INT} in the original DDL while the model keeps it as a
 * {@code String}; the conversion happens here, at the JDBC boundary.</p>
 */
@Repository
public class AccessLogJdbcAdapter implements AccessLogRepositoryPort {

	private static final String INSERT =
			"INSERT INTO TbAccessAddress (ipAddress, dtAccess, methodHttp, returnCode, localAccess) "
			+ "VALUES (?, ?, ?, ?, ?)";

	private final JdbcTemplate jdbc;

	public AccessLogJdbcAdapter(final JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	public void save(final AccessDetailLog detail) {
		jdbc.update(INSERT,
				detail.getAddressIp(),
				Timestamp.valueOf(detail.getDtAccess()),
				detail.getMethodHttp(),
				returnCode(detail.getReturnCode()),
				detail.getLocalAccess());
	}

	/**
	 * Converts the log's return code to the {@code INT} column type.
	 * A {@code null} code stays {@code NULL}; a non-numeric code fails the
	 * chunk, as it would on a strict MySQL server.
	 */
	private static SqlParameterValue returnCode(final String value) {
		Integer code = (value == null) ? null : Integer.valueOf(value);
		return new SqlParameterValue(Types.INTEGER, code);
	}

}
