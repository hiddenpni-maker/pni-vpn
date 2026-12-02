package ir.pnifox.desktop.core

import java.io.File
import java.util.concurrent.TimeUnit

object WindowsPrivilegeHelper {

    fun isWindows(): Boolean =
        System.getProperty("os.name").orEmpty().contains("Windows", ignoreCase = true)

    fun isPackagedExePath(commandPath: String): Boolean =
        commandPath.trim().endsWith("pnifox.exe", ignoreCase = true)

    fun isPackagedExe(): Boolean =
        isPackagedExePath(ProcessHandle.current().info().command().orElse(""))

    /**
     * Locale-independent check using `whoami /groups` SID `S-1-5-32-544` (Built-in Administrators)
     * plus `Enabled group` / `SE_GROUP_ENABLED`. Works on Windows 10 & Windows 11 in all UI languages.
     */
    fun isAdministrator(): Boolean = runCatching {
        val proc = ProcessBuilder("whoami", "/groups")
            .redirectErrorStream(true)
            .start()
        val out = proc.inputStream.bufferedReader(Charsets.UTF_8).readText()
        proc.waitFor(3, TimeUnit.SECONDS)
        out.lineSequence().any { line ->
            line.contains("S-1-5-32-544") && !line.contains("Deny", ignoreCase = true)
        }
    }.getOrDefault(false)

    fun buildRunAsPowerShellCommand(
        executablePath: String,
        args: List<String> = emptyList(),
        workingDirectory: String,
    ): String {
        val quotedExe = executablePath.replace("'", "''")
        val argExpr = if (args.isEmpty()) {
            ""
        } else {
            val joined = args.joinToString(" ") { arg ->
                "\"${arg.replace("\"", "\\\"")}\""
            }.replace("'", "''")
            " -ArgumentList '$joined'"
        }
        val quotedWorkDir = workingDirectory.replace("'", "''")
        return "try { Start-Process -FilePath '$quotedExe'$argExpr -WorkingDirectory '$quotedWorkDir' -Verb RunAs } catch { exit 1 }"
    }

    fun launchWithElevation(executablePath: String, elevate: Boolean = true): Process {
        if (!elevate) {
            return ProcessBuilder(executablePath).start()
        }
        val workDir = File(executablePath).parentFile?.absolutePath ?: File(System.getProperty("user.dir")).absolutePath
        val psCommand = buildRunAsPowerShellCommand(executablePath = executablePath, workingDirectory = workDir)
        return ProcessBuilder("powershell.exe", "-NoProfile", "-WindowStyle", "Hidden", "-Command", psCommand)
            .start()
    }

    fun relaunchAsAdministrator(
        extraArgs: List<String> = emptyList(),
        waitForUacDecision: Boolean = false,
    ): Result<Unit> = runCatching {
        val info = ProcessHandle.current().info()
        val cmd = info.command().orElse(null)
            ?: error("Unable to locate current pnifox executable path")
        val existingArgs = info.arguments().orElse(emptyArray()).toList()
        val args = (existingArgs + extraArgs).distinct()
        val workDir = File(System.getProperty("user.dir")).absolutePath
        val psCommand = buildRunAsPowerShellCommand(executablePath = cmd, args = args, workingDirectory = workDir)

        val proc = ProcessBuilder("powershell.exe", "-NoProfile", "-WindowStyle", "Hidden", "-Command", psCommand)
            .start()
        if (waitForUacDecision) {
            val finished = proc.waitFor(60, TimeUnit.SECONDS)
            if (!finished || proc.exitValue() != 0) {
                error("UAC elevation prompt was declined or did not complete")
            }
        }
        Unit
    }
}
