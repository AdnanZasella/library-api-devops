# Wait for Vault to fully start
Write-Host "Waiting for Vault to start..."
Start-Sleep -Seconds 5

# Store secrets in Vault (datasource credentials for the library app)
$headers = @{ "X-Vault-Token" = "my-dev-token" }
$body = @{
    data = @{
        "spring.datasource.username" = "sa"
        "spring.datasource.password" = "password"
    }
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:8200/v1/secret/data/library-app" `
        -Method PUT `
        -Headers $headers `
        -Body $body `
        -ContentType "application/json"
    Write-Host "Vault secrets configured successfully!"
} catch {
    Write-Host "Error configuring Vault: $_"
}
