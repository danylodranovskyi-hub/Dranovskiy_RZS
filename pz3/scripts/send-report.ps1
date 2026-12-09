param(
    [Parameter(Mandatory = $true)][string]$Month,
    [string]$BaseUrl = "http://localhost:8080"
)

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Invoke-RestMethod -Method Post -Uri "$BaseUrl/reports/send?month=$Month"
