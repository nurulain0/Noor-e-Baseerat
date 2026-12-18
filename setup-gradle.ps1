$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$base = Join-Path $env:LOCALAPPDATA 'NoorBaseeratGradle'
$zip = Join-Path $base 'gradle-8.9-bin.zip'
$exe = Join-Path $base 'gradle-8.9\bin\gradle.bat'
New-Item -ItemType Directory -Force $base | Out-Null
if (!(Test-Path $exe)) {
    Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-8.9-bin.zip' -OutFile $zip
    $expected = (Invoke-RestMethod 'https://services.gradle.org/distributions/gradle-8.9-bin.zip.sha256').Trim()
    if ((Get-FileHash $zip -Algorithm SHA256).Hash.ToLower() -ne $expected.ToLower()) { throw 'Gradle checksum mismatch' }
    Expand-Archive $zip $base -Force
}
if (!$env:JAVA_HOME -and (Test-Path 'C:\Program Files\Android\Android Studio\jbr')) { $env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr' }
# Generate the wrapper in an isolated Gradle project so Android SDK setup is not required yet.
$tempProject = Join-Path $base 'wrapper-bootstrap'
New-Item -ItemType Directory -Force $tempProject | Out-Null
Set-Content (Join-Path $tempProject 'settings.gradle') "rootProject.name = 'wrapper-bootstrap'"
& $exe -p $tempProject wrapper --gradle-version 8.9 --distribution-type bin
if ($LASTEXITCODE -ne 0) { throw 'Gradle wrapper generation failed. Check JDK and Android SDK.' }
Copy-Item (Join-Path $tempProject 'gradlew') $PSScriptRoot -Force
Copy-Item (Join-Path $tempProject 'gradlew.bat') $PSScriptRoot -Force
Copy-Item (Join-Path $tempProject 'gradle\wrapper\*') (Join-Path $PSScriptRoot 'gradle\wrapper') -Force
Write-Host 'Wrapper created. Open this folder in Android Studio.'
