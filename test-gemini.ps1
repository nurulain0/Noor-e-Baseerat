# Run locally; your key is not saved, printed, or passed on a command line.
$ErrorActionPreference = 'Stop'
$secret = Read-Host 'Enter private Gemini API key' -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)
try {
    $key = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
    $headers = @{ 'x-goog-api-key' = $key.Trim() }
    $base = 'https://generativelanguage.googleapis.com/v1beta/models'
    $result = Invoke-RestMethod -Uri $base -Headers $headers -TimeoutSec 30
    $result.models | Where-Object { $_.supportedGenerationMethods -contains 'generateContent' } | Select-Object name, displayName | Format-Table -AutoSize
    $model = Read-Host 'Enter model ID (without models/ prefix)'
    if ($model -notmatch '^[A-Za-z0-9._-]+$') { throw 'Invalid model ID' }
    $body = @{ contents = @(@{ parts = @(@{ text = 'Reply with only OK.' }) }) } | ConvertTo-Json -Depth 8 -Compress
    $response = Invoke-RestMethod -Uri "${base}/${model}:generateContent" -Headers $headers -Method Post -ContentType 'application/json' -Body $body -TimeoutSec 60
    $parts = $response.candidates[0].content.parts | Where-Object { -not $_.thought -and $_.text }
    if (-not $parts) { throw 'No generated text received' }
    Write-Host 'PASS: Gemini generated a response.' -ForegroundColor Green
} catch {
    if ($_.Exception.Response) { Write-Host ('Gemini HTTP ' + [int]$_.Exception.Response.StatusCode) -ForegroundColor Red }
    else { Write-Host 'Connection or configuration failed. Check internet, model and key.' -ForegroundColor Red }
    exit 1
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
    Remove-Variable key,headers,secret -ErrorAction SilentlyContinue
}
