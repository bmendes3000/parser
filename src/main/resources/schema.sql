-- Application tables for the parser job.
-- Idempotent (CREATE TABLE IF NOT EXISTS) and portable between MySQL and
-- the H2 test database, so it runs on every startup (spring.sql.init).
-- Column names, types and keys follow the original README DDL.

CREATE TABLE IF NOT EXISTS TbAccessAddress (
  ipAddress VARCHAR(50) NOT NULL,
  dtAccess TIMESTAMP NOT NULL,
  methodHttp VARCHAR(50) DEFAULT NULL,
  returnCode INT DEFAULT NULL,
  localAccess VARCHAR(300) DEFAULT NULL,
  PRIMARY KEY (ipAddress, dtAccess)
);

CREATE TABLE IF NOT EXISTS TbBlockedAddress (
  dtBlocked TIMESTAMP NOT NULL,
  addressIp VARCHAR(50) NOT NULL,
  threshold INT NOT NULL,
  description VARCHAR(200) NOT NULL,
  PRIMARY KEY (dtBlocked, addressIp)
);
