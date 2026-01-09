# =============================================
# Script de Test API d'Authentification
# Training Center - Backend JWT
# =============================================

Write-Host "`n=================================" -ForegroundColor Cyan
Write-Host "   Test API Authentification    " -ForegroundColor Cyan
Write-Host "=================================`n" -ForegroundColor Cyan

$baseUrl = "http://localhost:2203"

# ==================== Test 1: Endpoint Public ====================
Write-Host "[Test 1] Endpoint Public (sans authentification)" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/test/public" -Method GET
    Write-Host "✓ Succès:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "✗ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

# ==================== Test 2: Login ====================
Write-Host "`n[Test 2] Login avec admin/admin123" -ForegroundColor Yellow

$loginBody = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod `
        -Uri "$baseUrl/api/login" `
        -Method POST `
        -ContentType "application/json" `
        -Body $loginBody
    
    Write-Host "✓ Authentification réussie!" -ForegroundColor Green
    Write-Host "`nRéponse complète:" -ForegroundColor Cyan
    $loginResponse | ConvertTo-Json -Depth 3
    
    # Sauvegarder le token
    $token = $loginResponse.token
    Write-Host "`n✓ Token JWT reçu:" -ForegroundColor Green
    Write-Host $token.Substring(0, [Math]::Min(60, $token.Length))... -ForegroundColor Cyan
    
} catch {
    Write-Host "✗ Erreur lors du login: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "`n⚠️  Vérifiez que:" -ForegroundColor Yellow
    Write-Host "   1. Le serveur est démarré sur le port 2203" -ForegroundColor Gray
    Write-Host "   2. Un utilisateur 'admin' existe en base de données" -ForegroundColor Gray
    Write-Host "   3. Le mot de passe est 'admin123'" -ForegroundColor Gray
    exit
}

# ==================== Test 3: Validation Token ====================
Write-Host "`n[Test 3] Validation du Token" -ForegroundColor Yellow

$headers = @{
    Authorization = "Bearer $token"
}

try {
    $response = Invoke-RestMethod `
        -Uri "$baseUrl/api/validate-token" `
        -Method GET `
        -Headers $headers
    
    Write-Host "✓ Token valide!" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "✗ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

# ==================== Test 4: Info Utilisateur ====================
Write-Host "`n[Test 4] Récupération des informations utilisateur" -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod `
        -Uri "$baseUrl/api/me" `
        -Method GET `
        -Headers $headers
    
    Write-Host "✓ Informations récupérées!" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "✗ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

# ==================== Test 5: Endpoint Protégé ====================
Write-Host "`n[Test 5] Appel d'un endpoint protégé (avec token)" -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod `
        -Uri "$baseUrl/api/test/protected" `
        -Method GET `
        -Headers $headers
    
    Write-Host "✓ Accès autorisé!" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "✗ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

# ==================== Test 6: Sans Token (doit échouer) ====================
Write-Host "`n[Test 6] Appel endpoint protégé SANS token (doit échouer)" -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod `
        -Uri "$baseUrl/api/test/protected" `
        -Method GET
    
    Write-Host "✗ ERREUR: L'accès devrait être refusé!" -ForegroundColor Red
} catch {
    if ($_.Exception.Response.StatusCode -eq 401) {
        Write-Host "✓ Accès refusé comme prévu (401 Unauthorized)" -ForegroundColor Green
    } else {
        Write-Host "✗ Erreur inattendue: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# ==================== Résumé ====================
Write-Host "`n=================================" -ForegroundColor Cyan
Write-Host "      Tests Terminés!           " -ForegroundColor Cyan
Write-Host "=================================`n" -ForegroundColor Cyan

Write-Host "✓ Votre API est prête pour Angular!" -ForegroundColor Green
Write-Host "`nToken à utiliser dans Angular:" -ForegroundColor Yellow
Write-Host $token -ForegroundColor Cyan
Write-Host ""
