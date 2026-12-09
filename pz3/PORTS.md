# PORTS.md — Sales Port Map

Shared VM: localhost (for local development)
Formula: OFFSET = index × 10

| Student   | Index | API  | DB (internal)        | Nginx (public) |
|-----------|-------|------|-----------------------|-----------------|
| danadranovskij-232 | 0     | 5000 | 5432 / 27017          | 8080            |

Reserved: 22 (SSH).
Last verified: 2026-08-25, by danadranovskij-232, via `docker ps` + `ss -tulpn` (Lesson 2).