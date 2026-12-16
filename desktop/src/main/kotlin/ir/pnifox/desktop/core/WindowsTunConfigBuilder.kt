package ir.pnifox.desktop.core

import ir.pnifox.core.model.AppSettings
import ir.pnifox.core.model.IranPresetsCatalog
import ir.pnifox.core.model.ParsedRuleKind
import ir.pnifox.core.model.PnifoxRulesetsCatalog
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Generates Windows `sing-box` 1.14+ configurations for both:
 * 1. Full VPN / Wintun Layer-3 TUN (`buildTunBridgeConfig`)
 * 2. Local System Proxy Dual-Stack Gateway (`buildSystemGatewayConfig`)
 * Both expose authenticated local Controller API (`/traffic`) on `127.0.0.1:clashApiPort` so download/upload
 * speeds, totals, AdBlock, and Iran whitelist rulesets work identically across all engines & modes.
 */
object WindowsTunConfigBuilder {

    fun buildTunBridgeConfig(
        appSettings: AppSettings,
        socksPort: Int = 10818,
        clashApiPort: Int = 19090,
        clashSecret: String = "",
        bypassTargetIps: List<String> = emptyList(),
        dnsChangerOnly: Boolean = false,
        overrideResolver: String? = null,
        secondaryOverrideResolver: String? = null,
        rejectQuic: Boolean = false,
    ): String {
        val excludeCidrs = linkedSetOf<String>()
        if (appSettings.bypassPrivateLanEnabled) {
            excludeCidrs += listOf(
                "10.0.0.0/8",
                "172.16.0.0/12",
                "192.168.0.0/16",
                "169.254.0.0/16",
            )
            if (appSettings.ipv6Enabled) {
                excludeCidrs += listOf(
                    "fe80::/10",
                    "fc00::/7",
                )
            }
        }
        // Always exclude Cloudflare WARP/MASQUE tunnel endpoint prefixes from WinTUN's /1 split routes
        // so pnifox-core / aether QUIC UDP sockets stay pinned directly to the physical NIC and never
        // get hijacked or re-NATted when pnifox-tun activates.
        excludeCidrs += listOf(
            "162.159.192.0/24",
            "162.159.193.0/24",
            "162.159.198.0/24",
            "162.159.199.0/24",
        )
        val ipv4Regex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
        bypassTargetIps.map { it.trim() }.filter { ipv4Regex.matches(it) }.forEach { ip ->
            excludeCidrs += "$ip/32"
        }

        val routeRules = buildRouteRules(appSettings, bypassTargetIps, isTunMode = true, rejectQuic = rejectQuic)
        val inbounds = buildJsonArray {
            add(
                buildJsonObject {
                    put("type", "tun")
                    put("tag", "tun-in")
                    put("interface_name", "pnifox-tun")
                    putJsonArray("address") {
                        add(JsonPrimitive("172.19.0.1/30"))
                        if (appSettings.ipv6Enabled) {
                            add(JsonPrimitive("fdfe:dcba:9876::1/126"))
                        }
                    }
                    put("mtu", appSettings.mtu.coerceIn(1280, 1500))
                    put("auto_route", true)
                    // strict_route=true makes unsupported IPv6 immediately Network Unreachable on Windows
                    // (zero IPv6 leak AND avoids sing-box#4507 TCP RST hang when IPv6 is not tunneled)
                    // and blocks port-53 DNS leaks outside pnifox-tun.
                    put("strict_route", true)
                    put("stack", "mixed")
                    // Split default routes (/1 > /0) so Windows Ethernet/Wi-Fi default route can never
                    // hijack public traffic outside pnifox-tun. Only attach IPv6 prefixes when ipv6Enabled.
                    putJsonArray("route_address") {
                        add(JsonPrimitive("0.0.0.0/1"))
                        add(JsonPrimitive("128.0.0.0/1"))
                        if (appSettings.ipv6Enabled) {
                            add(JsonPrimitive("::/1"))
                            add(JsonPrimitive("8000::/1"))
                        }
                    }
                    if (excludeCidrs.isNotEmpty()) {
                        putJsonArray("route_exclude_address") {
                            excludeCidrs.forEach { add(JsonPrimitive(it)) }
                        }
                    }
                },
            )
        }
        return assembleConfig(
            appSettings = appSettings,
            upstreamSocksPort = socksPort,
            clashApiPort = clashApiPort,
            clashSecret = clashSecret,
            inbounds = inbounds,
            routeRules = routeRules,
            isTunMode = true,
            dnsChangerOnly = dnsChangerOnly,
            overrideResolver = overrideResolver,
            secondaryOverrideResolver = secondaryOverrideResolver,
        )
    }

    fun buildSystemGatewayConfig(
        appSettings: AppSettings,
        socksListenPort: Int = 10820,
        httpListenPort: Int = 10821,
        upstreamSocksPort: Int = 10818,
        clashApiPort: Int = 19090,
        clashSecret: String = "",
        bypassTargetIps: List<String> = emptyList(),
        dnsChangerOnly: Boolean = false,
        overrideResolver: String? = null,
        secondaryOverrideResolver: String? = null,
    ): String {
        val listenAddr = if (appSettings.allowLan) "0.0.0.0" else "127.0.0.1"
        val safeHttpPort = if (httpListenPort == socksListenPort) socksListenPort + 1 else httpListenPort
        val routeRules = buildRouteRules(appSettings, bypassTargetIps, isTunMode = false)
        val inbounds = buildJsonArray {
            add(
                buildJsonObject {
                    put("type", "socks")
                    put("tag", "socks-in")
                    put("listen", listenAddr)
                    put("listen_port", socksListenPort)
                },
            )
            add(
                buildJsonObject {
                    put("type", "http")
                    put("tag", "http-in")
                    put("listen", listenAddr)
                    put("listen_port", safeHttpPort)
                },
            )
        }
        return assembleConfig(
            appSettings = appSettings,
            upstreamSocksPort = upstreamSocksPort,
            clashApiPort = clashApiPort,
            clashSecret = clashSecret,
            inbounds = inbounds,
            routeRules = routeRules,
            isTunMode = false,
            dnsChangerOnly = dnsChangerOnly,
            overrideResolver = overrideResolver,
            secondaryOverrideResolver = secondaryOverrideResolver,
        )
    }

    private fun assembleConfig(
        appSettings: AppSettings,
        upstreamSocksPort: Int,
        clashApiPort: Int,
        clashSecret: String,
        inbounds: JsonArray,
        routeRules: List<JsonObject>,
        isTunMode: Boolean,
        dnsChangerOnly: Boolean = false,
        overrideResolver: String? = null,
        secondaryOverrideResolver: String? = null,
    ): String {
        val rawPrimary = overrideResolver?.ifBlank { null } ?: appSettings.localDns
        val sanitizedPrimary = if (rawPrimary.trim().equals("quic", ignoreCase = true)) {
            "10.202.10.10"
        } else {
            rawPrimary
        }
        val resolvedDns = buildSingBoxDnsServer(
            raw = sanitizedPrimary,
            detourTag = if (dnsChangerOnly) null else "socks-out",
        )
        val perAppProcs = if (isTunMode && !dnsChangerOnly && appSettings.perAppProxyEnabled) {
            appSettings.perAppPackages.map { it.trim() }.filter { it.isNotBlank() }
        } else {
            emptyList()
        }
        val perAppWhitelistActive = perAppProcs.isNotEmpty() && appSettings.perAppWhitelistMode
        val dnsRules = buildDnsRules(
            appSettings = appSettings,
            dnsChangerOnly = dnsChangerOnly,
            perAppProcs = perAppProcs,
            perAppWhitelistActive = perAppWhitelistActive,
        )
        val root = buildJsonObject {
            putJsonObject("log") {
                put("level", "warn")
            }
            putJsonObject("experimental") {
                putJsonObject("clash_api") {
                    put("external_controller", "127.0.0.1:$clashApiPort")
                    if (clashSecret.isNotBlank()) {
                        put("secret", clashSecret)
                    }
                }
            }
            putJsonObject("dns") {
                val rawFallback = if (dnsChangerOnly && !secondaryOverrideResolver.isNullOrBlank()) {
                    secondaryOverrideResolver
                } else {
                    appSettings.antiSanctionDns
                }
                val fallbackDirectIp = IranPresetsCatalog.sanitizeGamingDnsIp(rawFallback, fallback = "178.22.122.100")
                putJsonArray("servers") {
                    add(resolvedDns)
                    add(
                        buildJsonObject {
                            put("tag", "dns-direct")
                            put("type", "udp")
                            put("server", fallbackDirectIp)
                        },
                    )
                }
                if (dnsRules.isNotEmpty()) {
                    put("rules", JsonArray(dnsRules))
                }
                if (!dnsChangerOnly && !appSettings.ipv6Enabled) {
                    put("strategy", "ipv4_only")
                }
                put("final", if (perAppWhitelistActive) "dns-direct" else "dns-remote")
            }
            put("inbounds", inbounds)
            putJsonArray("outbounds") {
                add(
                    buildJsonObject {
                        put("type", "socks")
                        put("tag", "socks-out")
                        put("server", "127.0.0.1")
                        put("server_port", upstreamSocksPort)
                    },
                )
                add(
                    buildJsonObject {
                        put("type", "direct")
                        put("tag", "direct")
                    },
                )
            }
            putJsonObject("route") {
                if (isTunMode) {
                    put("auto_detect_interface", true)
                }
                put("default_domain_resolver", "dns-direct")
                val finalRules = buildList {
                    addAll(routeRules)
                    if (perAppProcs.isNotEmpty()) {
                        add(
                            buildJsonObject {
                                putJsonArray("process_name") {
                                    perAppProcs.forEach { add(JsonPrimitive(it)) }
                                }
                                put("outbound", if (appSettings.perAppWhitelistMode) "socks-out" else "direct")
                            },
                        )
                    }
                }
                put("rules", JsonArray(finalRules))
                put("final", if (dnsChangerOnly || perAppWhitelistActive) "direct" else "socks-out")
            }
        }
        return root.toString()
    }

    private fun buildDnsRules(
        appSettings: AppSettings,
        dnsChangerOnly: Boolean,
        perAppProcs: List<String>,
        perAppWhitelistActive: Boolean,
    ): List<JsonObject> {
        if (dnsChangerOnly) return emptyList()
        val rules = mutableListOf<JsonObject>()
        if (!appSettings.ipv6Enabled) {
            rules += buildJsonObject {
                putJsonArray("query_type") { add(JsonPrimitive("AAAA")) }
                put("action", "predefined")
                put("rcode", "NOERROR")
            }
        }
        if (appSettings.bypassIranEnabled || appSettings.customDirectRules.isNotBlank()) {
            val suffixes = mutableListOf<String>()
            val exact = mutableListOf<String>()
            val keywords = mutableListOf<String>()
            val regexes = mutableListOf<String>()
            if (appSettings.bypassIranEnabled) {
                suffixes += ".ir"
                suffixes += PnifoxRulesetsCatalog.iranPopularNonIrDomains
            }
            PnifoxRulesetsCatalog.parseCustomRules(appSettings.customDirectRules).forEach { entry ->
                when (entry.kind) {
                    ParsedRuleKind.DOMAIN_SUFFIX -> suffixes += entry.value
                    ParsedRuleKind.DOMAIN_EXACT -> exact += entry.value
                    ParsedRuleKind.DOMAIN_KEYWORD -> keywords += entry.value
                    ParsedRuleKind.DOMAIN_REGEX -> regexes += entry.value
                    ParsedRuleKind.IP_OR_CIDR -> Unit
                }
            }
            if (suffixes.isNotEmpty() || exact.isNotEmpty() || keywords.isNotEmpty() || regexes.isNotEmpty()) {
                rules += buildJsonObject {
                    if (exact.isNotEmpty()) putJsonArray("domain") { exact.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (suffixes.isNotEmpty()) putJsonArray("domain_suffix") { suffixes.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (keywords.isNotEmpty()) putJsonArray("domain_keyword") { keywords.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (regexes.isNotEmpty()) putJsonArray("domain_regex") { regexes.distinct().forEach { add(JsonPrimitive(it)) } }
                    put("action", "route")
                    put("server", "dns-direct")
                }
            }
        }
        if (perAppProcs.isNotEmpty()) {
            rules += buildJsonObject {
                putJsonArray("process_name") {
                    perAppProcs.forEach { add(JsonPrimitive(it)) }
                }
                put("action", "route")
                put("server", if (perAppWhitelistActive) "dns-remote" else "dns-direct")
            }
        }
        return rules
    }

    private fun buildSingBoxDnsServer(raw: String, detourTag: String?): JsonObject {
        val clean = raw.trim().ifBlank { "1.1.1.1" }
        var dohPath: String? = null
        val (type, host, port) = when {
            clean.startsWith("https://", ignoreCase = true) -> {
                val uri = runCatching { java.net.URI(clean) }.getOrNull()
                val rawHost = uri?.host?.takeIf { it.isNotBlank() }
                    ?: clean.removePrefix("https://").substringBefore('/').substringBefore(':')
                val rawPort = uri?.port?.takeIf { it in 1..65535 }
                    ?: clean.removePrefix("https://").substringBefore('/').substringAfter(':', "").toIntOrNull()
                    ?: 443
                dohPath = uri?.rawPath?.takeIf { it.isNotBlank() && it != "/" }
                Triple("https", rawHost, rawPort)
            }
            clean.startsWith("quic://", ignoreCase = true) -> {
                val u = clean.removePrefix("quic://").substringBefore('/')
                Triple("quic", u.substringBefore(':'), u.substringAfter(':', "").toIntOrNull() ?: 853)
            }
            clean.startsWith("tls://", ignoreCase = true) -> {
                val u = clean.removePrefix("tls://").substringBefore('/')
                Triple("tls", u.substringBefore(':'), u.substringAfter(':', "").toIntOrNull() ?: 853)
            }
            else -> {
                val rawHost = clean.substringBefore(':')
                val rawPort = clean.substringAfter(':', "").toIntOrNull() ?: 53
                // OpenRung & many volunteer relays block outbound port 53 (both UDP & TCP).
                // Auto-upgrade IP-literal DoH resolvers (1.1.1.1 / 8.8.8.8 / 9.9.9.9) to HTTPS/443
                // when routed through socks-out so DNS never times out on port 53.
                if (detourTag != null && rawPort == 53 && rawHost in setOf("1.1.1.1", "1.0.0.1", "8.8.8.8", "8.8.4.4", "9.9.9.9")) {
                    dohPath = "/dns-query"
                    Triple("https", rawHost, 443)
                } else {
                    Triple(if (detourTag != null) "tcp" else "udp", rawHost, rawPort)
                }
            }
        }
        return buildJsonObject {
            put("tag", "dns-remote")
            put("type", type)
            put("server", host)
            if (port != 53 && (type == "udp" || type == "tcp")) put("server_port", port)
            if (port != 443 && type == "https") put("server_port", port)
            if (port != 853 && (type == "tls" || type == "quic")) put("server_port", port)
            if (!dohPath.isNullOrBlank() && type == "https") put("path", dohPath)
            if (detourTag != null) put("detour", detourTag)
        }
    }

    private fun buildRouteRules(
        appSettings: AppSettings,
        bypassTargetIps: List<String>,
        isTunMode: Boolean,
        rejectQuic: Boolean = false,
    ): List<JsonObject> {
        val rules = mutableListOf<JsonObject>()

        // CRITICAL: Bypass local core daemons & JVM process BEFORE sniff and hijack-dns so their own
        // upstream sockets never loop back into WinTUN AND never pay the 300ms sniff timeout!
        val processBypass = listOf(
            "aether.exe",
            "xray.exe",
            "sing-box.exe",
            "mhrv-rs.exe",
            "dnstt-client.exe",
            "tor.exe",
            "psiphon-tunnel-core.exe",
            "firefox-vpn-core.exe",
            "pnifox-core.exe",
            "openrung-bridge.exe",
            "proton-bridge.exe",
            "opera-proxy.exe",
            "lyrebird.exe",
            "pnifox.exe",
            "java.exe",
            "javaw.exe",
            "aether",
            "xray",
            "sing-box",
            "mhrv-rs",
            "dnstt-client",
            "tor",
            "psiphon-tunnel-core",
            "firefox-vpn-core",
            "pnifox-core",
            "openrung-bridge",
            "proton-bridge",
            "opera-proxy",
            "lyrebird",
            "pnifox",
            "java",
        )
        rules += buildJsonObject {
            putJsonArray("process_name") { processBypass.forEach { add(JsonPrimitive(it)) } }
            put("outbound", "direct")
        }
        rules += buildJsonObject { put("action", "sniff") }

        if (isTunMode) {
            rules += buildJsonObject { put("protocol", "dns"); put("action", "hijack-dns") }
            if (rejectQuic) {
                rules += buildJsonObject { put("protocol", "quic"); put("action", "reject") }
                rules += buildJsonObject {
                    putJsonArray("ip_cidr") {
                        add(JsonPrimitive("8.8.8.8/32"))
                        add(JsonPrimitive("8.8.4.4/32"))
                        add(JsonPrimitive("1.1.1.1/32"))
                        add(JsonPrimitive("1.0.0.1/32"))
                        add(JsonPrimitive("9.9.9.9/32"))
                    }
                    putJsonArray("port") {
                        add(JsonPrimitive(443))
                        add(JsonPrimitive(853))
                    }
                    put("action", "reject")
                }
            }
            // When IPv6 tunneling is disabled, reject public IPv6 inside TUN so it never leaks direct
            // and apps immediately fall back to tunneled IPv4.
            if (!appSettings.ipv6Enabled) {
                rules += buildJsonObject {
                    putJsonArray("ip_cidr") {
                        add(JsonPrimitive("::/1"))
                        add(JsonPrimitive("8000::/1"))
                    }
                    put("action", "reject")
                }
            }
        }

        val ipv4Regex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
        val directHosts = mutableListOf<String>()
        val directCidrs = mutableListOf<String>()
        bypassTargetIps.map { it.trim() }.filter { it.isNotBlank() }.forEach { target ->
            if (ipv4Regex.matches(target)) directCidrs += "$target/32"
            else directHosts += target
        }
        if (directCidrs.isNotEmpty() || directHosts.isNotEmpty()) {
            rules += buildJsonObject {
                if (directCidrs.isNotEmpty()) putJsonArray("ip_cidr") { directCidrs.forEach { add(JsonPrimitive(it)) } }
                if (directHosts.isNotEmpty()) putJsonArray("domain_suffix") { directHosts.forEach { add(JsonPrimitive(it)) } }
                put("outbound", "direct")
            }
        }

        if (appSettings.blockAdsEnabled || appSettings.customBlockRules.isNotBlank()) {
            val custom = PnifoxRulesetsCatalog.parseCustomRules(appSettings.customBlockRules)
            val suffixes = mutableListOf<String>()
            val exact = mutableListOf<String>()
            val keywords = mutableListOf<String>()
            val cidrs = mutableListOf<String>()
            if (appSettings.blockAdsEnabled) {
                suffixes += PnifoxRulesetsCatalog.adBlockDomains
                keywords += PnifoxRulesetsCatalog.adBlockKeywords
            }
            custom.forEach { entry ->
                when (entry.kind) {
                    ParsedRuleKind.DOMAIN_SUFFIX -> suffixes += entry.value
                    ParsedRuleKind.DOMAIN_EXACT -> exact += entry.value
                    ParsedRuleKind.DOMAIN_KEYWORD -> keywords += entry.value
                    ParsedRuleKind.IP_OR_CIDR -> cidrs += if (entry.value.contains('/')) entry.value else "${entry.value}/32"
                    ParsedRuleKind.DOMAIN_REGEX -> Unit
                }
            }
            if (suffixes.isNotEmpty() || exact.isNotEmpty() || keywords.isNotEmpty() || cidrs.isNotEmpty()) {
                rules += buildJsonObject {
                    if (suffixes.isNotEmpty()) putJsonArray("domain_suffix") { suffixes.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (exact.isNotEmpty()) putJsonArray("domain") { exact.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (keywords.isNotEmpty()) putJsonArray("domain_keyword") { keywords.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (cidrs.isNotEmpty()) putJsonArray("ip_cidr") { cidrs.distinct().forEach { add(JsonPrimitive(it)) } }
                    put("action", "reject")
                }
            }
        }

        val customDirect = PnifoxRulesetsCatalog.parseCustomRules(appSettings.customDirectRules)
        if (appSettings.bypassIranEnabled || appSettings.bypassPrivateLanEnabled || customDirect.isNotEmpty()) {
            val suffixes = mutableListOf<String>()
            val exact = mutableListOf<String>()
            val keywords = mutableListOf<String>()
            val cidrs = mutableListOf<String>()
            if (appSettings.bypassIranEnabled) {
                suffixes += "ir"
                suffixes += PnifoxRulesetsCatalog.iranPopularNonIrDomains
            }
            customDirect.forEach { entry ->
                when (entry.kind) {
                    ParsedRuleKind.DOMAIN_SUFFIX -> suffixes += entry.value
                    ParsedRuleKind.DOMAIN_EXACT -> exact += entry.value
                    ParsedRuleKind.DOMAIN_KEYWORD -> keywords += entry.value
                    ParsedRuleKind.IP_OR_CIDR -> cidrs += if (entry.value.contains('/')) entry.value else "${entry.value}/32"
                    ParsedRuleKind.DOMAIN_REGEX -> Unit
                }
            }
            if (suffixes.isNotEmpty() || exact.isNotEmpty() || keywords.isNotEmpty() || cidrs.isNotEmpty()) {
                rules += buildJsonObject {
                    if (suffixes.isNotEmpty()) putJsonArray("domain_suffix") { suffixes.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (exact.isNotEmpty()) putJsonArray("domain") { exact.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (keywords.isNotEmpty()) putJsonArray("domain_keyword") { keywords.distinct().forEach { add(JsonPrimitive(it)) } }
                    if (cidrs.isNotEmpty()) putJsonArray("ip_cidr") { cidrs.distinct().forEach { add(JsonPrimitive(it)) } }
                    put("outbound", "direct")
                }
            }
            if (appSettings.bypassPrivateLanEnabled) {
                rules += buildJsonObject {
                    put("ip_is_private", true)
                    put("outbound", "direct")
                }
            }
        }
        return rules
    }
}
