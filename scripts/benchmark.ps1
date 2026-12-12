
$ErrorActionPreference = "Stop"

Set-Location (Split-Path -Parent $PSScriptRoot)

$baseUrl = "http://localhost:3001"
$threadCounts = @(1, 2, 4, 6, 8)
$repetitions = 3
$expectedTests = 51

$timestamp = Get-Date -Format "yyyy-MM-dd_HH-mm-ss"
$outputFolder = "benchmarks/$timestamp"

New-Item -ItemType Directory -Force -Path $outputFolder |
    Out-Null

$health = Invoke-WebRequest `
    -Uri "$baseUrl/ping" `
    -UseBasicParsing

if ($health.StatusCode -ne 201) {
    throw "Local API health check failed."
}

$results = @()

foreach ($threads in $threadCounts) {

    for ($run = 1; $run -le $repetitions; $run++) {

        Write-Host ""
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host "Threads: $threads | Run: $run/$repetitions"
        Write-Host "========================================" -ForegroundColor Cyan

        $logFile = "$outputFolder/threads-$threads-run-$run.log"

        $parallel = "methods"

        if ($threads -eq 1) {
            $parallel = "none"
        }

        $previousPreference = $ErrorActionPreference
        $ErrorActionPreference = "Continue"

        & mvn -B clean test `
            "-DbaseUrl=$baseUrl" `
            "-Dparallel=$parallel" `
            "-DthreadCount=$threads" `
            "-Dstyle.color=never" 2>&1 |
            ForEach-Object { $_.ToString() } |
            Tee-Object -FilePath $logFile |
            Out-Host

        $exitCode = $LASTEXITCODE
        $ErrorActionPreference = $previousPreference

        $content = Get-Content $logFile -Raw

        $testMatch = [regex]::Match(
            $content,
            'Tests run:\s*(\d+),\s*Failures:\s*(\d+),\s*Errors:\s*(\d+),\s*Skipped:\s*(\d+),\s*Time elapsed:\s*([\d.]+)\s*s'
        )

        $buildMatch = [regex]::Match(
            $content,
            'Total time:\s*([\d.]+)\s*s'
        )

        $total = $null
        $failures = $null
        $errors = $null
        $skipped = $null
        $passed = $null
        $executionTime = $null
        $buildTime = $null

        if ($testMatch.Success) {

            $total = [int]$testMatch.Groups[1].Value
            $failures = [int]$testMatch.Groups[2].Value
            $errors = [int]$testMatch.Groups[3].Value
            $skipped = [int]$testMatch.Groups[4].Value

            $passed = $total - $failures - $errors - $skipped

            $executionTime = [double]$testMatch.Groups[5].Value
        }

        if ($buildMatch.Success) {
            $buildTime = [double]$buildMatch.Groups[1].Value
        }

        $status = "FAILED"

        if (
            $exitCode -eq 0 -and
            $total -eq $expectedTests -and
            $passed -eq $expectedTests
        ) {
            $status = "PASSED"
        }

        $results += [PSCustomObject]@{
            Threads       = $threads
            Run           = $run
            TotalTests    = $total
            Passed        = $passed
            Failures      = $failures
            Errors        = $errors
            Skipped       = $skipped
            ExecutionTime = $executionTime
            MavenBuildTime = $buildTime
            Status        = $status
        }

        $results |
            Export-Csv "$outputFolder/results.csv" `
                -NoTypeInformation

    }
}

$summary = foreach ($threads in $threadCounts) {

    $runs = @(
        $results |
        Where-Object { $_.Threads -eq $threads }
    )

    $successful = @(
        $runs |
        Where-Object { $_.Status -eq "PASSED" }
    )

    $average = $null
    $minimum = $null
    $maximum = $null

    if ($successful.Count -gt 0) {

        $stats = $successful |
            Measure-Object ExecutionTime `
                -Average -Minimum -Maximum

        $average = [math]::Round($stats.Average, 3)
        $minimum = $stats.Minimum
        $maximum = $stats.Maximum
    }

    [PSCustomObject]@{
        Threads          = $threads
        SuccessfulRuns   = $successful.Count
        TotalRuns        = $runs.Count
        AverageSeconds   = $average
        FastestSeconds   = $minimum
        SlowestSeconds   = $maximum
    }
}

$summary |
    Export-Csv "$outputFolder/summary.csv" `
        -NoTypeInformation

Write-Host ""
Write-Host "BENCHMARK RESULTS" -ForegroundColor Green

$results | Format-Table -AutoSize

Write-Host ""
Write-Host "BENCHMARK SUMMARY" -ForegroundColor Green

$summary | Format-Table -AutoSize

Write-Host ""
Write-Host "Results saved to: $outputFolder" -ForegroundColor Cyan
