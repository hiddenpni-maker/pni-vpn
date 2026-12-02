package ir.pnifox.core.vpn

import ir.pnifox.core.model.ConnectionError
import ir.pnifox.core.model.RecoveryAction

/**
 * Analyzes core failure logs and active connection mode to produce clear, human-readable
 * Persian/English root-cause explanations and directly actionable 1-tap recovery suggestions.
 */
object ConnectionErrorAdvisor {

    fun diagnose(
        rawError: ConnectionError,
        lastLogLine: String,
        usePsiphon: Boolean,
        isAkamaiCdn: Boolean,
        isMasqueHttp2: Boolean,
        isDnsSection: Boolean = false,
    ): ConnectionError {
        if (rawError is ConnectionError.MissingBinary || rawError is ConnectionError.PermissionDenied) {
            return rawError
        }
        val combined = buildString {
            append(lastLogLine)
            append(' ')
            append(rawError.reasonEn)
        }.lowercase()

        return when {
            isDnsSection ||
                combined.contains("port 53") ||
                combined.contains("no such host") ||
                combined.contains("dns") && (combined.contains("timeout") || combined.contains("refused") || combined.contains("blocked")) -> {
                ConnectionError.DnsBlocked(
                    reasonEn = "DNS resolution or UDP/53 looks blocked or hijacked on this ISP. Try Emergency DNS Tunnel (DoH/DoT) or Akamai CDN Fronting.",
                    reasonFa = "اختلال در DNS یا مسدود شدن پورت ۵۳ روی این اپراتور شناسایی شد. از اتصال اضطراری DNS (DoH) یا فرانتینگ Akamai CDN استفاده کنید.",
                    suggestions = listOf(
                        RecoveryAction.TRY_DNS_TUNNEL,
                        RecoveryAction.SWITCH_AKAMAI_CDN,
                        RecoveryAction.ENABLE_FRAGMENT,
                        RecoveryAction.OPEN_LOGS,
                    ),
                )
            }

            combined.contains("register") ||
                combined.contains("identity") ||
                combined.contains("unauthorized") ||
                combined.contains("status 403") ||
                combined.contains("status 429") ||
                combined.contains("aether-masque.toml") ||
                combined.contains("aether-wg.toml") -> {
                ConnectionError.HandshakeTimeout(
                    reasonEn = "WARP key registration or identity verification failed on this network. Renew WARP keys, enable Fragment, or switch to Akamai CDN.",
                    reasonFa = "ثبت یا اعتبارسنجی کلید WARP روی این شبکه با خطا مواجه شد. ساخت کلید جدید WARP، فعال‌سازی Fragment یا سوییچ به فرانتینگ Akamai CDN را امتحان کنید.",
                    suggestions = listOf(
                        RecoveryAction.RENEW_WARP_KEYS,
                        RecoveryAction.ENABLE_FRAGMENT,
                        RecoveryAction.SWITCH_AKAMAI_CDN,
                        RecoveryAction.OPEN_LOGS,
                    ),
                )
            }

            isAkamaiCdn || combined.contains("akamai") || combined.contains("cdn-front") -> {
                ConnectionError.HandshakeTimeout(
                    reasonEn = "All Akamai / CDN cascade batches timed out on this modem or blackout route. Run 'Deep Modem Scan', switch CDN Set to 'All Sets (Auto)', or use Emergency DNS Tunnel (DoH/DNSTT).",
                    reasonFa = "تلاش‌های پی‌درپی اکامای و CDN روی این مودم یا شبکه نت‌ملی متصل نشد. «اسکن عمیق مودم» را بزنید، پکیج را روی حالت خودکار (همه پکیج‌ها) بگذارید یا از تانل اضطراری DNS / DNSTT استفاده کنید.",
                    suggestions = listOf(
                        RecoveryAction.OPEN_CLOUDFLARE_SCANNER,
                        RecoveryAction.TRY_DNS_TUNNEL,
                        RecoveryAction.SWITCH_WARP_PSIPHON,
                        RecoveryAction.OPEN_LOGS,
                    ),
                )
            }

            usePsiphon && (
                combined.contains("psiphon") ||
                    combined.contains("trydatastoreopendb") ||
                    combined.contains("tunnel exit")
                ) -> {
                ConnectionError.HandshakeTimeout(
                    reasonEn = "Psiphon layer did not finish connecting in time. Try Direct WARP (faster without Psiphon), switch to Akamai CDN, or re-scan a fresh IP.",
                    reasonFa = "لایه سایفون در زمان مقرر متصل نشد. می‌توانید با WARP مستقیم (بدون سایفون) وصل شوید، به فرانتینگ Akamai CDN سوییچ کنید یا آی‌پی تازه اسکن کنید.",
                    suggestions = listOf(
                        RecoveryAction.SWITCH_DIRECT_WARP,
                        RecoveryAction.SWITCH_AKAMAI_CDN,
                        RecoveryAction.RESCAN_FRESH_ENDPOINT,
                        RecoveryAction.OPEN_LOGS,
                    ),
                )
            }

            combined.contains("tunnel startup timed out") ||
                combined.contains("data-plane validation timed out") ||
                combined.contains("handshake") ||
                combined.contains("timed out") ||
                combined.contains("i/o timeout") ||
                combined.contains("eof") ||
                combined.contains("connection reset") -> {
                val extraFa = if (isMasqueHttp2) " (آی‌پی فعلی یا پورت ۴۴۳ روی این اپراتور محدود شده)" else " (احتمالاً آی‌پی یا پورت فعلی فیلتر است)"
                val extraEn = if (isMasqueHttp2) " (current edge IP or TCP/443 may be throttled on this ISP)" else " (current edge IP or port may be filtered)"
                ConnectionError.HandshakeTimeout(
                    reasonEn = "Tunnel handshake timed out$extraEn. Re-scan a fresh IP, enable Fragment, or try Akamai CDN Fronting.",
                    reasonFa = "تایم‌اوت در برقراری تانل$extraFa. اسکن مجدد آی‌پی تازه، روشن کردن Fragment یا سوییچ به فرانتینگ Akamai CDN پیشنهاد می‌شود.",
                    suggestions = listOf(
                        RecoveryAction.RESCAN_FRESH_ENDPOINT,
                        RecoveryAction.ENABLE_FRAGMENT,
                        RecoveryAction.SWITCH_AKAMAI_CDN,
                        RecoveryAction.OPEN_CLOUDFLARE_SCANNER,
                    ),
                )
            }

            else -> {
                val snippet = lastLogLine.trim().take(90)
                val suffixEn = if (snippet.isNotBlank()) " ($snippet)" else ""
                val suffixFa = if (snippet.isNotBlank()) " ($snippet)" else ""
                ConnectionError.HandshakeTimeout(
                    reasonEn = "Connection did not complete$suffixEn. Try re-scanning a fresh IP, enabling Fragment, or switching to an alternative method (Akamai CDN / DNS Tunnel).",
                    reasonFa = "اتصال کامل نشد$suffixFa. اسکن مجدد آی‌پی تازه، فعال‌سازی Fragment یا امتحان روش اتصال جایگزین (Akamai CDN یا تونل DNS) را بزنید.",
                    suggestions = listOf(
                        RecoveryAction.RESCAN_FRESH_ENDPOINT,
                        RecoveryAction.ENABLE_FRAGMENT,
                        RecoveryAction.SWITCH_AKAMAI_CDN,
                        RecoveryAction.TRY_DNS_TUNNEL,
                        RecoveryAction.OPEN_LOGS,
                    ),
                )
            }
        }
    }
}
