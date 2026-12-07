package ir.pnifox.core.vpn

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.UUID

data class WorkerProxyIpPreset(
    val labelEn: String,
    val labelFa: String,
    val value: String,
)

data class WorkerCleanEdgePreset(
    val labelEn: String,
    val labelFa: String,
    val address: String,
)

data class WorkerPortPreset(
    val labelEn: String,
    val labelFa: String,
    val port: Int,
    val tls: Boolean,
)

data class WorkerDeployRequest(
    val apiToken: String,
    val accountId: String = "",
    val workerName: String = "",
    val uuid: String = UUID.randomUUID().toString(),
    val wsPath: String = "",
    val proxyIp: String = "ProxyIP.DE.CMLiussss.net:443",
    val cleanEdgeAddress: String = "104.16.132.229",
    val serverPort: Int = 443,
    val activeSocksPort: Int? = null,
)

data class WorkerDeployResult(
    val success: Boolean,
    val workerUrl: String = "",
    val workerName: String = "",
    val accountId: String = "",
    val uuid: String = "",
    val wsPath: String = "",
    val proxyIp: String = "",
    val vlessUri: String = "",
    val messageEn: String = "",
    val messageFa: String = "",
)

/**
 * Direct, client-side Cloudflare Worker VLESS-over-WebSocket deployer (zero third-party middleman).
 *
 * - Auto-discovers Account ID & `*.workers.dev` subdomain using the user's own Cloudflare API Token
 * - Deploys a clean, self-contained ES module (`worker.mjs`) with zero KV/D1 dependencies (eliminates Error 1101)
 * - Generates a unique random UUID & WebSocket path per deployment with dynamic Proxy IP fallback
 * - Optional routing through pnifox's active SOCKS5 tunnel when `api.cloudflare.com` is throttled locally
 */
object CloudflareWorkerDeployer {

    const val SIGNUP_URL: String = "https://dash.cloudflare.com/sign-up"
    const val TOKEN_CREATE_URL: String =
        "https://dash.cloudflare.com/profile/api-tokens?permissionGroupKeys=%5B%7B%22key%22%3A%22workers_scripts%22%2C%22type%22%3A%22edit%22%7D%2C%7B%22key%22%3A%22account_settings%22%2C%22type%22%3A%22read%22%7D%5D&accountId=*&zoneId=all&name=pnifox-worker"
    const val DASHBOARD_URL: String = "https://dash.cloudflare.com/"
    private const val CF_API_BASE: String = "https://api.cloudflare.com/client/v4"

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val rng = SecureRandom()

    val proxyIpPresets: List<WorkerProxyIpPreset> = listOf(
        WorkerProxyIpPreset("Germany Relay (DE)", "رله آلمان (DE - پیشنهادی)", "ProxyIP.DE.CMLiussss.net:443"),
        WorkerProxyIpPreset("Netherlands / EU Relay", "رله اروپا / هلند (EU)", "ProxyIP.US.CMLiussss.net:443"),
        WorkerProxyIpPreset("Singapore Relay (SG)", "رله سنگاپور (SG)", "ProxyIP.SG.CMLiussss.net:443"),
        WorkerProxyIpPreset("Oracle Cloud Relay", "رله اوراکل (Oracle)", "ProxyIP.Oracle.CMLiussss.net:443"),
        WorkerProxyIpPreset("Direct Only (No Proxy IP)", "بدون Proxy IP (فقط سایت‌های غیرکلادفلر)", ""),
    )

    val cleanEdgePresets: List<WorkerCleanEdgePreset> = listOf(
        WorkerCleanEdgePreset("Cloudflare Clean IP (104.16.132.229)", "آی‌پی تمیز پیش‌فرض (104.16.132.229)", "104.16.132.229"),
        WorkerCleanEdgePreset("Cloudflare Clean IP (104.17.3.81)", "آی‌پی تمیز جایگزین (104.17.3.81)", "104.17.3.81"),
        WorkerCleanEdgePreset("chatgpt.com (CF Anycast)", "دامنه chatgpt.com (کلادفلر)", "chatgpt.com"),
        WorkerCleanEdgePreset("Worker Domain Directly", "مستقیم دامنه خود ورکر", ""),
    )

    val nonTlsPorts: Set<Int> = setOf(80, 8080, 8880, 2052, 2082, 2086, 2095)

    val portPresets: List<WorkerPortPreset> = listOf(
        WorkerPortPreset("443 (TLS Default)", "۴۴۳ (TLS پیش‌فرض)", 443, true),
        WorkerPortPreset("8443 (Alt TLS)", "۸۴۴۳ (TLS جایگزین)", 8443, true),
        WorkerPortPreset("2053 (Alt TLS)", "۲۰۵۳ (TLS جایگزین)", 2053, true),
        WorkerPortPreset("8080 (No-TLS / Anti-DPI)", "۸۰۸۰ (بدون TLS — ضد اختلال)", 8080, false),
        WorkerPortPreset("8880 (Alt No-TLS)", "۸۸۸۰ (بدون TLS جایگزین)", 8880, false),
    )

    fun generateRandomWorkerName(): String {
        val alphabet = "abcdefghjkmnpqrstuvwxyz23456789"
        val suffix = buildString {
            repeat(6) { append(alphabet[rng.nextInt(alphabet.length)]) }
        }
        return "edge-node-$suffix"
    }

    fun generateRandomWsPath(): String {
        val alphabet = "abcdefghjkmnpqrstuvwxyz23456789"
        val token = buildString {
            repeat(8) { append(alphabet[rng.nextInt(alphabet.length)]) }
        }
        return "/ws-$token"
    }

    fun sanitizeWorkerName(raw: String): String {
        val cleaned = raw.trim().lowercase()
            .replace(Regex("[^a-z0-9-]"), "-")
            .replace(Regex("-+"), "-")
            .trim('-')
        return if (cleaned.length in 3..54) cleaned else generateRandomWorkerName()
    }

    fun buildVlessUri(
        workerHost: String,
        uuid: String,
        wsPath: String,
        cleanEdgeAddress: String = "",
        port: Int = 443,
        proxyIp: String = "",
        remark: String = "pnifox Personal Worker",
    ): String {
        val targetAddr = cleanEdgeAddress.trim().ifBlank { workerHost }
        val normalizedPath = if (wsPath.startsWith("/")) wsPath else "/$wsPath"
        val fullPath = if (proxyIp.isNotBlank()) {
            "$normalizedPath?ed=2048&proxyip=${urlEncode(proxyIp.trim())}"
        } else {
            "$normalizedPath?ed=2048"
        }
        val encPath = urlEncode(fullPath)
        val encRemark = urlEncode(remark)
        val useTls = port !in nonTlsPorts
        return if (useTls) {
            "vless://$uuid@$targetAddr:$port?encryption=none&security=tls&sni=$workerHost&fp=chrome&alpn=http%2F1.1&type=ws&host=$workerHost&path=$encPath#$encRemark"
        } else {
            "vless://$uuid@$targetAddr:$port?encryption=none&security=none&type=ws&host=$workerHost&path=$encPath#$encRemark"
        }
    }

    suspend fun deployPersonalWorker(req: WorkerDeployRequest): WorkerDeployResult = withContext(Dispatchers.IO) {
        val token = req.apiToken.trim()
        if (token.length < 16) {
            return@withContext WorkerDeployResult(
                success = false,
                messageEn = "Please paste a valid Cloudflare API Token first.",
                messageFa = "لطفاً ابتدا یک Cloudflare API Token معتبر وارد کنید.",
            )
        }

        val client = RealSpeedTestEngine.buildSpeedOkHttpClient(
            socksPort = req.activeSocksPort?.takeIf { it in 1..65535 },
            connectTimeoutMs = 12_000L,
            readTimeoutMs = 20_000L,
            writeTimeoutMs = 20_000L,
            maxIdleConnections = 2,
        )

        try {
            // 1. Resolve Account ID (manual or auto-discovered from Cloudflare API)
            val accountId = req.accountId.trim().ifBlank {
                fetchPrimaryAccountId(client, token)
                    ?: return@withContext WorkerDeployResult(
                        success = false,
                        messageEn = "Could not auto-detect Account ID. Check token permissions (Account Settings: Read + Workers Scripts: Edit) or enter Account ID manually.",
                        messageFa = "شناسه اکانت (Account ID) خودکار پیدا نشد. دسترسی توکن را چک کنید (Workers Scripts: Edit + Account: Read) یا Account ID را دستی وارد کنید.",
                    )
            }

            // 2. Discover or ensure workers.dev subdomain
            val subdomain = fetchWorkersSubdomain(client, token, accountId)
                ?: return@withContext WorkerDeployResult(
                    success = false,
                    accountId = accountId,
                    messageEn = "No workers.dev subdomain found on this account. Open Cloudflare Dashboard -> Workers & Pages once to activate your free workers.dev subdomain.",
                    messageFa = "ساب‌دامین workers.dev روی این اکانت فعال نیست. یک بار در داشبورد کلادفلر وارد بخش Workers & Pages شوید تا ساب‌دامین رایگان شما فعال شود.",
                )

            val workerName = sanitizeWorkerName(req.workerName)
            val uuid = req.uuid.trim().ifBlank { UUID.randomUUID().toString() }
            val wsPath = req.wsPath.trim().ifBlank { generateRandomWsPath() }.let {
                if (it.startsWith("/")) it else "/$it"
            }
            val proxyIp = req.proxyIp.trim()
            val scriptJs = generateWorkerModuleJs(
                uuid = uuid,
                wsPath = wsPath,
                defaultProxyIp = proxyIp,
            )

            // 3. Upload ES Module Worker via Cloudflare Workers API (no KV/D1 required -> zero Error 1101)
            val metadataJson = """{"main_module":"worker.mjs","compatibility_date":"2024-09-23"}"""
            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "metadata",
                    null,
                    metadataJson.toRequestBody("application/json".toMediaType()),
                )
                .addFormDataPart(
                    "worker.mjs",
                    "worker.mjs",
                    scriptJs.toRequestBody("application/javascript+module".toMediaType()),
                )
                .build()

            val deployHttpReq = Request.Builder()
                .url("$CF_API_BASE/accounts/$accountId/workers/scripts/$workerName")
                .header("Authorization", "Bearer $token")
                .put(multipart)
                .build()

            val deployRespBody = client.newCall(deployHttpReq).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val cfErr = extractCloudflareError(bodyStr)
                    return@withContext WorkerDeployResult(
                        success = false,
                        accountId = accountId,
                        messageEn = "Deploy failed (HTTP ${resp.code}): $cfErr",
                        messageFa = "خطا در دیپلوی ورکر (HTTP ${resp.code}): $cfErr",
                    )
                }
                bodyStr
            }
            if (!isCloudflareSuccess(deployRespBody)) {
                val cfErr = extractCloudflareError(deployRespBody)
                return@withContext WorkerDeployResult(
                    success = false,
                    accountId = accountId,
                    messageEn = "Cloudflare rejected worker script: $cfErr",
                    messageFa = "کلادفلر اسکریپت را رد کرد: $cfErr",
                )
            }

            // 4. Enable workers.dev route for this script
            val enableReq = Request.Builder()
                .url("$CF_API_BASE/accounts/$accountId/workers/scripts/$workerName/subdomain")
                .header("Authorization", "Bearer $token")
                .post("""{"enabled":true}""".toRequestBody("application/json".toMediaType()))
                .build()
            runCatching {
                client.newCall(enableReq).execute().use { it.body?.close() }
            }

            val workerHost = "$workerName.$subdomain.workers.dev"
            val vlessUri = buildVlessUri(
                workerHost = workerHost,
                uuid = uuid,
                wsPath = wsPath,
                cleanEdgeAddress = req.cleanEdgeAddress,
                port = req.serverPort.coerceIn(1, 65535),
                proxyIp = proxyIp,
                remark = "CF-Worker-$workerName",
            )

            WorkerDeployResult(
                success = true,
                workerUrl = "https://$workerHost",
                workerName = workerName,
                accountId = accountId,
                uuid = uuid,
                wsPath = wsPath,
                proxyIp = proxyIp,
                vlessUri = vlessUri,
                messageEn = "Personal Worker '$workerHost' deployed & ready! Added directly to your Servers list.",
                messageFa = "سرور شخصی '$workerHost' با موفقیت ساخته شد و مستقیم به لیست سرورهای شما اضافه شد!",
            )
        } catch (t: Throwable) {
            val detail = t.message ?: t.javaClass.simpleName
            WorkerDeployResult(
                success = false,
                messageEn = "Connection error to Cloudflare API: $detail (if blocked on your ISP, connect AETHER or Firefox VPN first and retry).",
                messageFa = "خطا در ارتباط با API کلادفلر: $detail (اگر روی اینترنت شما باز نمی‌شود، اول AETHER یا Firefox VPN را روشن کنید و دوباره بزنید).",
            )
        }
    }

    private fun fetchPrimaryAccountId(client: okhttp3.OkHttpClient, token: String): String? = runCatching {
        val req = Request.Builder()
            .url("$CF_API_BASE/accounts?per_page=5")
            .header("Authorization", "Bearer $token")
            .get()
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val root = json.parseToJsonElement(resp.body?.string().orEmpty()).jsonObject
            val arr = root["result"]?.jsonArray ?: return@use null
            arr.firstOrNull()?.jsonObject?.get("id")?.jsonPrimitive?.content?.trim()?.takeIf { it.isNotBlank() }
        }
    }.getOrNull()

    private fun fetchWorkersSubdomain(client: okhttp3.OkHttpClient, token: String, accountId: String): String? = runCatching {
        val req = Request.Builder()
            .url("$CF_API_BASE/accounts/$accountId/workers/subdomain")
            .header("Authorization", "Bearer $token")
            .get()
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val root = json.parseToJsonElement(resp.body?.string().orEmpty()).jsonObject
            root["result"]?.jsonObject?.get("subdomain")?.jsonPrimitive?.content?.trim()?.takeIf { it.isNotBlank() }
        }
    }.getOrNull()

    private fun isCloudflareSuccess(body: String): Boolean = runCatching {
        json.parseToJsonElement(body).jsonObject["success"]?.jsonPrimitive?.booleanOrNull == true
    }.getOrDefault(false)

    private fun extractCloudflareError(body: String): String = runCatching {
        val root = json.parseToJsonElement(body).jsonObject
        val errs = root["errors"]?.jsonArray
        val first = errs?.firstOrNull()?.jsonObject
        val code = first?.get("code")?.jsonPrimitive?.content
        val msg = first?.get("message")?.jsonPrimitive?.content
        if (!msg.isNullOrBlank()) {
            if (!code.isNullOrBlank()) "[$code] $msg" else msg
        } else {
            body.take(180)
        }
    }.getOrElse { body.take(180) }

    private fun urlEncode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")

    /**
     * Generates a clean, zero-dependency Cloudflare Workers ES Module (`worker.mjs`)
     * implementing standard VLESS-over-WebSocket with dynamic Proxy IP fallback and safe error handling.
     */
    fun generateWorkerModuleJs(
        uuid: String,
        wsPath: String,
        defaultProxyIp: String,
    ): String {
        val hexId = uuid.replace("-", "").lowercase()
        val safePath = if (wsPath.startsWith("/")) wsPath else "/$wsPath"
        val safeProxy = defaultProxyIp.replace("\\", "").replace("\"", "").trim()
        return """
import { connect } from 'cloudflare:sockets';

const NODE_ID = "$hexId";
const WS_ROUTE = "$safePath";
const DEFAULT_RELAY = "$safeProxy";

export default {
  async fetch(request) {
    try {
      const url = new URL(request.url);
      const upgrade = (request.headers.get('Upgrade') || '').toLowerCase();
      if (upgrade !== 'websocket') {
        return new Response('<html><head><title>Edge Service</title></head><body><h3>Service Online</h3></body></html>', {
          status: 200,
          headers: { 'content-type': 'text/html; charset=utf-8' },
        });
      }
      if (WS_ROUTE !== '/' && !url.pathname.startsWith(WS_ROUTE)) {
        return new Response('Not Found', { status: 404 });
      }
      const relayOverride = (url.searchParams.get('proxyip') || DEFAULT_RELAY).trim();
      return handleWsRelay(request, relayOverride);
    } catch (err) {
      return new Response('Edge error: ' + (err && err.message ? err.message : 'unknown'), { status: 500 });
    }
  },
};

function handleWsRelay(request, relayAddr) {
  const pair = new WebSocketPair();
  const [client, server] = Object.values(pair);
  server.accept();

  let remoteSocket = null;
  let remoteWriter = null;
  let headerParsed = false;
  let isDnsUdp = false;
  let dnsHeaderSent = false;
  let dnsRespHeader = new Uint8Array([0, 0]);
  let dnsBuf = new Uint8Array(0);
  let queue = Promise.resolve();

  const earlyHeader = request.headers.get('sec-websocket-protocol') || '';
  const safeClose = (ws) => {
    try { if (ws.readyState === 1 || ws.readyState === 2) ws.close(); } catch (_) {}
  };

  const pumpRemoteToWs = async (sock, respHeader, onZeroByteFallback) => {
    let hasIncomingData = false;
    let sentHeader = false;
    const reader = sock.readable.getReader();
    try {
      while (true) {
        const { done, value } = await reader.read();
        if (done) break;
        if (server.readyState !== 1) break;
        if (value && value.byteLength > 0) {
          hasIncomingData = true;
          if (!sentHeader) {
            const merged = new Uint8Array(respHeader.length + value.length);
            merged.set(respHeader, 0);
            merged.set(value, respHeader.length);
            server.send(merged);
            sentHeader = true;
          } else {
            server.send(value);
          }
        }
      }
    } catch (_) {
    } finally {
      try { reader.releaseLock(); } catch (_) {}
    }
    if (!hasIncomingData && onZeroByteFallback && server.readyState === 1) {
      try { if (remoteWriter) remoteWriter.close(); } catch (_) {}
      try { if (remoteSocket) remoteSocket.close(); } catch (_) {}
      await onZeroByteFallback();
      return;
    }
    safeClose(server);
  };

  const connectAndPipe = async (h, p, firstChunk, respHeader, fallbackFn) => {
    const s = connect({ hostname: h, port: p });
    const w = s.writable.getWriter();
    remoteSocket = s;
    remoteWriter = w;
    if (firstChunk && firstChunk.byteLength > 0) {
      await w.write(firstChunk);
    }
    pumpRemoteToWs(s, respHeader, fallbackFn);
  };

  const openTarget = async (host, port, firstChunk, respHeader) => {
    const retryViaRelay = relayAddr
      ? async () => {
          try {
            const [rHost, rPort] = splitHostPort(relayAddr, 443);
            await connectAndPipe(rHost, rPort, firstChunk, respHeader, null);
          } catch (_) {
            safeClose(server);
          }
        }
      : null;

    try {
      await connectAndPipe(host, port, firstChunk, respHeader, retryViaRelay);
    } catch (_) {
      if (retryViaRelay) {
        await retryViaRelay();
      } else {
        safeClose(server);
      }
    }
  };

  const handleDnsUdpChunk = async (chunk) => {
    if (!chunk || chunk.byteLength === 0) return;
    const combined = new Uint8Array(dnsBuf.length + chunk.length);
    combined.set(dnsBuf, 0);
    combined.set(chunk, dnsBuf.length);
    dnsBuf = combined;

    while (dnsBuf.length >= 2) {
      const msgLen = (dnsBuf[0] << 8) | dnsBuf[1];
      if (dnsBuf.length < 2 + msgLen) break;
      const query = dnsBuf.slice(2, 2 + msgLen);
      dnsBuf = dnsBuf.slice(2 + msgLen);
      try {
        const doh = await fetch('https://1.1.1.1/dns-query', {
          method: 'POST',
          headers: { 'content-type': 'application/dns-message' },
          body: query,
        });
        const ans = new Uint8Array(await doh.arrayBuffer());
        if (server.readyState !== 1) return;
        const lenPrefix = new Uint8Array([(ans.length >> 8) & 0xff, ans.length & 0xff]);
        if (!dnsHeaderSent) {
          const out = new Uint8Array(dnsRespHeader.length + 2 + ans.length);
          out.set(dnsRespHeader, 0);
          out.set(lenPrefix, dnsRespHeader.length);
          out.set(ans, dnsRespHeader.length + 2);
          server.send(out);
          dnsHeaderSent = true;
        } else {
          const out = new Uint8Array(2 + ans.length);
          out.set(lenPrefix, 0);
          out.set(ans, 2);
          server.send(out);
        }
      } catch (_) {}
    }
  };

  const processChunk = async (chunk) => {
    if (isDnsUdp) {
      await handleDnsUdpChunk(chunk);
      return;
    }
    if (headerParsed) {
      if (remoteWriter) await remoteWriter.write(chunk);
      return;
    }
    const parsed = parseVlessHeader(chunk, NODE_ID);
    if (!parsed.ok) {
      safeClose(server);
      return;
    }
    headerParsed = true;
    const respHeader = new Uint8Array([parsed.version, 0]);
    const payload = chunk.slice(parsed.payloadOffset);
    if (parsed.isUdp) {
      if (parsed.port !== 53) {
        safeClose(server);
        return;
      }
      isDnsUdp = true;
      dnsRespHeader = respHeader;
      await handleDnsUdpChunk(payload);
      return;
    }
    await openTarget(parsed.host, parsed.port, payload, respHeader);
  };

  const enqueue = (bytes) => {
    queue = queue
      .then(() => processChunk(bytes))
      .catch(() => safeClose(server));
  };

  if (earlyHeader) {
    try {
      const earlyBytes = decodeBase64Url(earlyHeader);
      if (earlyBytes.byteLength > 0) enqueue(earlyBytes);
    } catch (_) {}
  }

  server.addEventListener('message', (ev) => {
    const bytes = ev.data instanceof ArrayBuffer ? new Uint8Array(ev.data) : new Uint8Array(0);
    if (bytes.byteLength > 0) enqueue(bytes);
  });

  server.addEventListener('close', () => {
    try { if (remoteWriter) remoteWriter.close(); } catch (_) {}
    try { if (remoteSocket) remoteSocket.close(); } catch (_) {}
  });

  return new Response(null, { status: 101, webSocket: client });
}

function splitHostPort(raw, defaultPort) {
  const s = raw.trim();
  const idx = s.lastIndexOf(':');
  if (idx > 0 && s.indexOf(':') === idx) {
    const p = parseInt(s.slice(idx + 1), 10);
    return [s.slice(0, idx), Number.isFinite(p) && p > 0 ? p : defaultPort];
  }
  return [s, defaultPort];
}

function decodeBase64Url(input) {
  const b64 = input.replace(/-/g, '+').replace(/_/g, '/');
  const bin = atob(b64);
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}

function parseVlessHeader(buf, expectedHex) {
  if (buf.byteLength < 24) return { ok: false };
  const version = buf[0];
  let hex = '';
  for (let i = 1; i <= 16; i++) hex += buf[i].toString(16).padStart(2, '0');
  if (hex !== expectedHex) return { ok: false };
  const optLen = buf[17];
  const cmd = buf[18 + optLen];
  if (cmd !== 1 && cmd !== 2) return { ok: false };
  const portIdx = 19 + optLen;
  const port = (buf[portIdx] << 8) | buf[portIdx + 1];
  const addrType = buf[portIdx + 2];
  let idx = portIdx + 3;
  let host = '';
  if (addrType === 1) {
    host = Array.from(buf.slice(idx, idx + 4)).join('.');
    idx += 4;
  } else if (addrType === 2) {
    const len = buf[idx++];
    host = new TextDecoder().decode(buf.slice(idx, idx + len));
    idx += len;
  } else if (addrType === 3) {
    const parts = [];
    for (let i = 0; i < 8; i++) {
      parts.push(((buf[idx + i * 2] << 8) | buf[idx + i * 2 + 1]).toString(16));
    }
    host = parts.join(':');
    idx += 16;
  } else {
    return { ok: false };
  }
  return { ok: true, version, isUdp: cmd === 2, host, port, payloadOffset: idx };
}
""".trimIndent()
    }
}
