param(
    [string]$AssetsRoot = "$env:USERPROFILE\.gradle\caches\fabric-loom\assets",
    [int]$Parallel = 20,
    [int]$ChunkSize = 20
)

$index = Get-ChildItem (Join-Path $AssetsRoot "indexes") -Filter "*.json" | Select-Object -First 1
if (-not $index) { throw "No asset index found in $AssetsRoot\indexes" }

$json = Get-Content $index.FullName -Raw | ConvertFrom-Json
$objectsDir = Join-Path $AssetsRoot "objects"

$missing = New-Object System.Collections.Generic.List[object]
foreach ($p in ($json.objects.PSObject.Properties | ForEach-Object { $_.Value })) {
    $hash = $p.hash
    $target = Join-Path $objectsDir ($hash.Substring(0, 2) + "\" + $hash)
    if (-not (Test-Path $target)) {
        $missing.Add([pscustomobject]@{ Hash = $hash; Target = $target })
    }
}

Write-Host "Missing assets: $($missing.Count)"
$curl = (Get-Command curl.exe).Source
$done = 0
$failed = 0

for ($i = 0; $i -lt $missing.Count; $i += $ChunkSize) {
    $chunk = $missing[$i..([Math]::Min($i + $ChunkSize - 1, $missing.Count - 1))]
    $args = @('--parallel', '--parallel-max', "$Parallel", '--create-dirs', '-sS', '--fail')
    foreach ($item in $chunk) {
        $url = 'https://resources.download.minecraft.net/' + $item.Hash.Substring(0, 2) + '/' + $item.Hash
        $args += @('-o', $item.Target, $url)
    }
    & $curl @args
    if ($LASTEXITCODE -eq 0) { $done += $chunk.Count } else { $failed++ }
    Write-Host ("Progress: {0}/{1}" -f [Math]::Min($i + $ChunkSize, $missing.Count), $missing.Count)
}

# Verify and retry individually anything still missing
$retry = $missing | Where-Object { -not (Test-Path $_.Target) }
foreach ($item in $retry) {
    $url = 'https://resources.download.minecraft.net/' + $item.Hash.Substring(0, 2) + '/' + $item.Hash
    & $curl --create-dirs -sS --fail -o $item.Target $url
}
$still = $missing | Where-Object { -not (Test-Path $_.Target) }
Write-Host "Still missing: $($still.Count)"
$still | Select-Object -First 10 | ForEach-Object { Write-Host $_.Hash }
