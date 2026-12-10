package com.ef.adapters.out.persistence;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.ef.domain.model.BlockedAddress;
import com.ef.domain.model.FilterParams;
import com.ef.domain.ports.out.BlockedAddressRepositoryPort;

/**
 * JDBC adapter for {@code TbBlockedAddress} and for the query that finds the
 * addresses to block in {@code TbAccessAddress}.
 *
 * <p>SQL preserved from the original {@code AccessFilterQuery}, except for
 * the {@code DbParser.} schema prefix: the schema now comes from the JDBC
 * URL, so the database name is configurable.</p>
 */
@Repository
public class BlockedAddressJdbcAdapter implements BlockedAddressRepositoryPort {

	private static final String FIND_BY_PARAMS =
			"SELECT a.ipAddress, COUNT(a.ipAddress) as threshold "
			+ "FROM TbAccessAddress a "
			+ "WHERE a.dtAccess BETWEEN ? AND ? "
			+ "GROUP BY a.ipAddress "
			+ "HAVING COUNT(a.ipAddress) > ?";

	private static final String INSERT =
			"INSERT INTO TbBlockedAddress (dtBlocked, addressIp, threshold, description) "
			+ "VALUES (?, ?, ?, ?)";

	private final JdbcTemplate jdbc;

	public BlockedAddressJdbcAdapter(final JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	public List<BlockedAddress> findByParams(final FilterParams param) {
		return jdbc.query(FIND_BY_PARAMS,
				ps -> {
					ps.setTimestamp(1, Timestamp.valueOf(param.startDate()));
					ps.setTimestamp(2, Timestamp.valueOf(param.endDate()));
					ps.setInt(3, param.threshold());
				},
				(rs, rowNum) -> {
					BlockedAddress address = new BlockedAddress();
					address.setAddressIp(rs.getString("ipAddress"));
					address.setThreshold(rs.getInt("threshold"));
					return address;
				});
	}

	@Override
	public void save(final BlockedAddress block) {
		jdbc.update(INSERT,
				Timestamp.valueOf(block.getDtBlock()),
				block.getAddressIp(),
				block.getThreshold(),
				block.getDescription());
	}

}
