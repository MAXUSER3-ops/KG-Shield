# KG Shield — Error Help Guide

This guide explains common KG Shield scan and update errors. Error wording can vary by Android version and network provider.

## HTTP and update errors

| Error | Meaning | Safe next step |
|---|---|---|
| **404 — Not Found** | The server could not find the requested file or update resource at that address. | Check that the update URL is correct and try again later. |
| **401 — Unauthorized** | The service did not accept the request's authentication. | Check the service configuration; do not share API keys in chat or commit them to the repository. |
| **403 — Forbidden** | The server understood the request but refused access. | Check permissions or whether the service allows the request. |
| **408 — Request Timeout** | The server did not receive the request in time. | Check your connection and retry. |
| **429 — Too Many Requests** | The service is rate-limiting requests. | Wait before retrying; avoid repeatedly pressing update. |
| **500 — Internal Server Error** | The server encountered an unexpected problem. | Wait and retry later. |
| **502 — Bad Gateway** | A gateway received an invalid response from another server. | Retry later. |
| **503 — Service Unavailable** | The service is temporarily unavailable or overloaded. | Retry later. |
| **504 — Gateway Timeout** | A gateway did not receive a timely response. | Check your connection and retry later. |

## Android, file and connection errors

| Error | Meaning | Safe next step |
|---|---|---|
| **No internet / DNS lookup failed** | The device cannot reach the update server or resolve its address. | Check Wi-Fi and try opening another trusted website. |
| **Permission denied / SecurityException** | Android did not grant KG Shield access to the selected folder or file. | Select the folder again using Android's folder picker and grant read access. |
| **File not found** | A selected file may have been moved or removed during the scan. | Select the folder again and repeat the scan. |
| **Unable to open file** | Android or the storage provider could not provide a readable stream. | Check that the file is still available and that the provider supports reading it. |
| **Invalid signature database** | The downloaded database did not pass KG Shield's format checks. | Keep the previous database, retry later, and report the issue. |
| **Unknown error** | KG Shield could not classify the problem. | Retry once, note the full error message, and report it with private information removed. |

## What a result means

- **Known threat:** the file's SHA-256 hash matched an indicator in the local database. Treat the result cautiously and use a trusted security product for a second opinion.
- **No known match:** no hash in the current database matched. This does **not** prove the file is safe.
- **Scan error:** KG Shield could not read or inspect that file. It was not classified as clean.

KG Shield only scans the folder selected by the user and files Android permits it to read. It does not scan other apps' private storage or protected system areas.

## Threat-intelligence source

KG Shield's optional hash feed uses the MalwareBazaar community API from abuse.ch. The updater retrieves recent detection metadata (SHA-256 hashes and family labels only); it does not download malware samples. MalwareBazaar requires an API Auth-Key and applies fair-use terms. A missing key leaves the existing database unchanged.

- [MalwareBazaar API documentation](https://bazaar.abuse.ch/api/)
- [KG Shield source repository](https://github.com/MAXUSER3-ops/KG-Shield)

Never send passwords, API keys, personal files, or private device information in a bug report.
