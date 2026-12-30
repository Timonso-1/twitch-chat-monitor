package de.timonso.twitchchatmonitor.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import de.timonso.twitchchatmonitor.config.DbConfig
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.slf4j.LoggerFactory

object DatabaseFactory {
    private val log = LoggerFactory.getLogger(javaClass)

    fun init(cfg: DbConfig) {
        val dataSource = HikariDataSource(HikariConfig().apply {
            jdbcUrl = "jdbc:postgresql://${cfg.host}:${cfg.port}/${cfg.database}" +
                    "?ApplicationName=twitch-chat-monitor&reWriteBatchedInserts=true"
            username = cfg.user
            password = cfg.password
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 5
            poolName = "twitch-chat-monitor"
        })
        Database.connect(dataSource)
        transaction {
            SchemaUtils.create(Channels, Messages, ModerationActions, Events, Users)
        }
        log.info("Datenbankverbindung zu {}:{}/{} hergestellt", cfg.host, cfg.port, cfg.database)
    }
}
