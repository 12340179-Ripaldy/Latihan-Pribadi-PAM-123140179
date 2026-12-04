package id.ac.itera.laporkampus.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.db.LaporKampusDb

actual class DriverFactory(
    private val url: String = "jdbc:sqlite:laporkampus.db",
) {
    actual fun createDriver(): SqlDriver =
        JdbcSqliteDriver(url = url, schema = LaporKampusDb.Schema)
}
