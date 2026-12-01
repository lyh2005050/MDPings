package com.sekusarisu.mdpings.vpings.data.mappers

import com.sekusarisu.mdpings.vpings.data.networking.dto.DashboardServerDto
import com.sekusarisu.mdpings.vpings.domain.Host
import com.sekusarisu.mdpings.vpings.domain.Server
import com.sekusarisu.mdpings.vpings.domain.Status
import java.time.Instant

/**
 * 把面板 2.5.0 `/api/v1/server` 返回的服务器对象映射为领域模型 [Server]。
 * 旧版哪吒 1.5.x 的 details 接口与外层 result/status 结构已废弃，这里直接对齐新版 data/state/geoip 结构。
 */
fun DashboardServerDto.toDashboardServer(): Server {
    return Server(
        id = id,
        name = name,
        tag = publicNote.ifBlank { note.ifBlank { "N/A" } },
        lastActive = parseLastActiveEpochMillis(lastActive),
        ipv4 = geoip.ip.ipv4Addr,
        ipv6 = geoip.ip.ipv6Addr,
        validIp = geoip.ip.ipv4Addr,
        displayIndex = displayIndex,
        hideForGuest = false,
        host = host.toDashboardHost(geoip.countryCode),
        status = state.toDashboardStatus()
    )
}

private fun com.sekusarisu.mdpings.vpings.data.networking.dto.Host.toDashboardHost(countryCode: String): Host {
    return Host(
        platform = platform,
        platformVersion = platformVersion,
        cpu = cpu,
        memTotal = memTotal,
        diskTotal = diskTotal,
        swapTotal = swapTotal,
        arch = arch,
        virtualization = virtualization,
        bootTime = bootTime.toInt(),
        countryCode = countryCode,
        version = version
    )
}

private fun com.sekusarisu.mdpings.vpings.data.networking.dto.State.toDashboardStatus(): Status {
    return Status(
        cpu = cpu,
        memUsed = memUsed,
        swapUsed = swapUsed,
        diskUsed = diskUsed,
        netInTransfer = netInTransfer,
        netOutTransfer = netOutTransfer,
        netInSpeed = netInSpeed,
        netOutSpeed = netOutSpeed,
        uptime = uptime,
        load1 = load1,
        load5 = load5,
        load15 = load15,
        tcpConnCount = tcpConnCount.toInt(),
        udpConnCount = udpConnCount.toInt(),
        processCount = processCount.toInt(),
        gpu = 0
    )
}

/** ISO-8601 时间字符串转 epoch 毫秒；解析失败返回 0。 */
private fun parseLastActiveEpochMillis(lastActive: String?): Long {
    if (lastActive.isNullOrBlank()) return 0L
    return try {
        Instant.parse(lastActive).toEpochMilli()
    } catch (e: Exception) {
        0L
    }
}
