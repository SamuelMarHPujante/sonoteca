-- para crear:
-- psql -U postgres -h localhost -f "C:\Users\legoc\Desktop\DAM\sonoteca\db_ejecutables\[...].sql"

CREATE DATABASE sonoteca;
CREATE USER sonoteca WITH PASSWORD 'sonoteca';
GRANT ALL PRIVILEGES ON DATABASE sonoteca TO sonoteca;

\c sonoteca
GRANT ALL ON SCHEMA public TO sonoteca;