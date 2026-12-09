param(
    [Parameter(Mandatory = $true)][string]$Manager,
    [Parameter(Mandatory = $true)][string]$Product,
    [Parameter(Mandatory = $true)][decimal]$Amount,
    [Parameter(Mandatory = $true)][string]$Region,
    [Parameter(Mandatory = $true)][string]$Date,
    [string]$BaseUrl = "http://localhost:8080"
)

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$body = @{
    manager = $Manager
    product = $Product
    amount  = $Amount
    region  = $Region
    date    = $Date
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "$BaseUrl/sales" `
    -ContentType "application/json; charset=utf-8" `
    -Body ([System.Text.Encoding]::UTF8.GetBytes($body))
