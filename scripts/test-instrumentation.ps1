param(
    [string]$TestClass = "",
    [switch]$CheckOnly
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot

$adb = Join-Path $env:LOCALAPPDATA `
    "Android\Sdk\platform-tools\adb.exe"

if (-not (Test-Path $adb)) {
    throw "ADB executable not found: $adb"
}

Write-Host ""
Write-Host "SmartStudy Instrumentation Test Guard"
Write-Host "====================================="

$deviceOutput = & $adb devices

if ($LASTEXITCODE -ne 0) {
    throw "Failed to query ADB devices."
}

$devices = @(
    $deviceOutput | Where-Object {
        $_ -match '^\S+\s+\S+' -and
        $_ -notmatch '^List of devices' -and
        $_ -notmatch '^\*'
    }
)

if ($devices.Count -ne 1) {
    throw "Exactly one Android emulator must be connected."
}

if ($devices[0] -notmatch '^(emulator-\d+)\s+device\s*$') {
    throw "Unsafe environment. Only emulators are allowed."
}

$serial = $Matches[1]

function Get-DeviceProperty {
    param([string]$Name)

    $value = & $adb -s $serial shell getprop $Name

    if ($LASTEXITCODE -ne 0) {
        throw "Failed to read device property: $Name"
    }

    return "$value".Trim()
}

if ((Get-DeviceProperty "ro.kernel.qemu") -ne "1") {
    throw "Device is not a verified emulator."
}

if ((Get-DeviceProperty "sys.boot_completed") -ne "1") {
    throw "Android has not completed booting."
}

$apiLevel = Get-DeviceProperty "ro.build.version.sdk"

$packages = & $adb -s $serial shell pm list packages

if ($LASTEXITCODE -ne 0) {
    throw "Failed to query installed packages."
}

if ($packages -match '^package:com\.example\.smartstudy\s*$') {
    throw "Production package detected. Testing blocked."
}

Write-Host ""
Write-Host "Device: $serial" -ForegroundColor Green
Write-Host "Android API: $apiLevel" -ForegroundColor Green
Write-Host "Emulator verified." -ForegroundColor Green
Write-Host "Android boot completed." -ForegroundColor Green
Write-Host "Production package absent." -ForegroundColor Green

if ($CheckOnly) {
    Write-Host ""
    Write-Host "Safety checks passed. No tests executed." `
        -ForegroundColor Green
    return
}

$gradleArgs = @(
    "connectedDebugAndroidTest",
    "--stacktrace"
)

if (-not [string]::IsNullOrWhiteSpace($TestClass)) {
    $gradleArgs += `
        "-Pandroid.testInstrumentationRunnerArguments.class=$TestClass"
}

$previousSerial = $env:ANDROID_SERIAL
$env:ANDROID_SERIAL = $serial

Push-Location $projectRoot

try {
    & .\gradlew.bat @gradleArgs

    if ($LASTEXITCODE -ne 0) {
        throw "Instrumentation tests failed."
    }

    Write-Host ""
    Write-Host "Instrumentation tests completed successfully." `
        -ForegroundColor Green
}
finally {
    Pop-Location
    $env:ANDROID_SERIAL = $previousSerial
}