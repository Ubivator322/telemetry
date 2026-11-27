import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

class Database {

    public Connection connection;
    public Statement statement;

    public Database(String fileName) throws Exception {
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection("jdbc:sqlite:" + fileName);
        statement = connection.createStatement();

        // при каждом запуске база создается заново
        statement.execute("DROP TABLE IF EXISTS telemetry");
        statement.execute("DROP TABLE IF EXISTS invalid_log");
        statement.execute("DROP TABLE IF EXISTS trends");
        statement.execute("DROP TABLE IF EXISTS wal");

        statement.execute("CREATE TABLE telemetry (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ts INTEGER, source INTEGER, name TEXT, type TEXT, value TEXT)");

        statement.execute("CREATE TABLE invalid_log (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ts INTEGER, source INTEGER, name TEXT, type TEXT, value TEXT)");

        statement.execute("CREATE TABLE trends (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ts INTEGER, source INTEGER, name TEXT, type TEXT, value TEXT)");

        statement.execute("CREATE TABLE wal (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ts INTEGER, operation TEXT, payload TEXT)");

        // сохраняем не каждую строку, а раз в секунду
        connection.setAutoCommit(false);
    }

    public void saveTelemetry(Measurement m, long ts) throws Exception {
        statement.execute("INSERT INTO telemetry(ts, source, name, type, value) VALUES ("
                + ts + ", " + m.source + ", '" + m.name + "', '" + m.type + "', '" + m.value + "')");
    }

    public void saveInvalid(Measurement m, long ts) throws Exception {
        statement.execute("INSERT INTO invalid_log(ts, source, name, type, value) VALUES ("
                + ts + ", " + m.source + ", '" + m.name + "', '" + m.type + "', '" + m.value + "')");
    }

    public void saveTrendWithWal(Measurement m, long ts) throws Exception {
        String payload = m.source + "|" + m.name + "|" + m.type + "|" + m.value;

        // сначала пишем в журнал, потом уже в таблицу трендов
        statement.execute("INSERT INTO wal(ts, operation, payload) VALUES ("
                + ts + ", 'INSERT trend', '" + payload + "')");

        statement.execute("INSERT INTO trends(ts, source, name, type, value) VALUES ("
                + ts + ", " + m.source + ", '" + m.name + "', '" + m.type + "', '" + m.value + "')");
    }

    public void commit() throws Exception {
        connection.commit();
    }

    public void close() throws Exception {
        statement.close();
        connection.close();
    }
}
