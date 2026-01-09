param(
  [switch]$Install
)
$ErrorActionPreference = 'Stop'
Push-Location "c:\Users\HP\Downloads\training-center (2)\training-center\frontend\front"
try {
  if ($Install) {
    Write-Host "Installing dependencies..." -ForegroundColor Cyan
    npm install
  }
  Write-Host "Starting Angular dev server..." -ForegroundColor Cyan
  npm start
}
finally {
  Pop-Location
}
