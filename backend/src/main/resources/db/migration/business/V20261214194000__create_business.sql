-- The Business module owns the "business" schema. No other module reads these tables.
CREATE SCHEMA business;

-- A business is the tenant itself, so this table has no business_id column.
-- Every other module's tables get one.
CREATE TABLE business.business
(
  id         UUID                     NOT NULL,
  name       VARCHAR(120)             NOT NULL,
  -- IANA time zone ID, e.g. Europe/Warsaw. Times are stored in UTC and converted with it.
  time_zone  VARCHAR(64)              NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id)
);
