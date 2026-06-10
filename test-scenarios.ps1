$ProgressPreference = 'SilentlyContinue';

Write-Host "--- 1. Get all tiers ---"
Invoke-RestMethod -Uri "http://localhost:8080/api/plans/tiers" -Method GET | ConvertTo-Json -Depth 3
Write-Host ""

Write-Host "--- 2. Subscribe Demo User (ID: 1) to MONTHLY plan (ID: 1) and SILVER tier (ID: 1) ---"
Invoke-RestMethod -Uri "http://localhost:8080/api/subscriptions/subscribe" -Method POST -Headers @{"X-User-Id"="1"; "Content-Type"="application/json"} -Body '{"planId": 1, "tierId": 1}' | ConvertTo-Json
Write-Host ""

Write-Host "--- 3. Check current subscription ---"
Invoke-RestMethod -Uri "http://localhost:8080/api/subscriptions/me" -Method GET -Headers @{"X-User-Id"="1"} | ConvertTo-Json
Write-Host ""

Write-Host "--- 4. Try to upgrade to GOLD (ID: 2) - Should Fail due to criteria ---"
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/subscriptions/upgrade" -Method POST -Headers @{"X-User-Id"="1"; "Content-Type"="application/json"} -Body '{"tierId": 2}' | ConvertTo-Json
} catch {
    Write-Host "Expected Failure:" $_.Exception.Message
}
Write-Host ""

Write-Host "--- 5. Simulate 5 large orders to unlock GOLD ---"
for ($i = 0; $i -lt 5; $i++) {
    Invoke-RestMethod -Uri "http://localhost:8080/api/users/1/orders" -Method POST -Headers @{"Content-Type"="application/json"} -Body '{"orderValue": 150.0}' | Out-Null
}
Write-Host "Orders placed successfully."
Write-Host ""

Write-Host "--- 6. Upgrade to GOLD again - Should Succeed ---"
Invoke-RestMethod -Uri "http://localhost:8080/api/subscriptions/upgrade" -Method POST -Headers @{"X-User-Id"="1"; "Content-Type"="application/json"} -Body '{"tierId": 2}' | ConvertTo-Json
Write-Host ""

Write-Host "--- 7. Check current subscription (Should now be GOLD) ---"
Invoke-RestMethod -Uri "http://localhost:8080/api/subscriptions/me" -Method GET -Headers @{"X-User-Id"="1"} | ConvertTo-Json
Write-Host ""

Write-Host "--- 8. Cancel Subscription ---"
Invoke-RestMethod -Uri "http://localhost:8080/api/subscriptions/cancel" -Method POST -Headers @{"X-User-Id"="1"} | Out-Null
Write-Host "Subscription cancelled."
Write-Host ""

Write-Host "--- 9. Check subscription status after cancellation ---"
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/subscriptions/me" -Method GET -Headers @{"X-User-Id"="1"} | ConvertTo-Json
} catch {
    Write-Host "Expected Failure (No active subscription):" $_.Exception.Message
}
