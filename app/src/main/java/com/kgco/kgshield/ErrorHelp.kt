package com.kgco.kgshield

object ErrorHelp {
    const val GUIDE_URL = "https://github.com/MAXUSER3-ops/KG-Shield/blob/main/HELP.md"

    fun explain(raw: String): String {
        val code = Regex("""(?:HTTP\\s*)?(\\d{3})""", RegexOption.IGNORE_CASE)
            .find(raw)?.groupValues?.get(1)
        return when (code) {
            "404" -> "The requested file or update resource was not found."
            "401" -> "The service did not accept the request's authentication."
            "403" -> "The server refused access to this resource."
            "408" -> "The request timed out."
            "429" -> "The service is receiving too many requests. Wait before retrying."
            "500" -> "The server encountered an internal error."
            "502" -> "A gateway received an invalid server response."
            "503" -> "The service is temporarily unavailable."
            "504" -> "A gateway timed out while waiting for a server."
            else -> when {
                raw.contains("UnknownHost", true) || raw.contains("unable to resolve", true) ->
                    "The device could not find the update server. Check your connection."
                raw.contains("timeout", true) ->
                    "The connection took too long. Check Wi-Fi and retry."
                raw.contains("permission", true) || raw.contains("SecurityException", true) ->
                    "Android did not grant access to this file or folder. Select the folder again."
                raw.contains("not found", true) ->
                    "The requested file could not be found."
                else -> "KG Shield could not complete this operation. See the online guide for safe troubleshooting."
            }
        }
    }
}
