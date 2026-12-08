param(
    [Parameter(Mandatory)][string]$Source,
    [Parameter(Mandatory)][string]$Project,
    [string]$Destination = 'IMB11-Mods/JavaEditionMods',
    [int]$Concurrency = 4,
    [switch]$Apply
)

$ErrorActionPreference = 'Stop'
$projectLabel = "project:$Project"
$types = [ordered]@{
    Bug = @('bug')
    Feature = @('feature request', 'enhancement', 'feature')
    Task = @('task')
}
$dropped = @($types.Values | ForEach-Object { $_ }) + 'duplicate'

$query = '.[] | select(.pull_request == null) | {number, locked, reason: .active_lock_reason, labels: [.labels[] | {name, color, description}]}'
$issues = @(gh api --paginate "repos/$Source/issues?state=all&per_page=100" --jq $query | ForEach-Object { $_ | ConvertFrom-Json })
if ($LASTEXITCODE) { throw "Could not list issues in $Source." }
$existing = @(gh label list --repo $Destination --limit 1000 --json name --jq '.[].name')
if ($LASTEXITCODE) { throw "Could not list labels in $Destination." }

$plan = foreach ($issue in $issues) {
    $names = @($issue.labels | ForEach-Object name)
    [pscustomobject]@{
        Number = $issue.number
        Locked = $issue.locked
        LockReason = $issue.reason
        Type = $types.Keys | Where-Object { $types[$_] | Where-Object { $_ -in $names } } | Select-Object -First 1
        Labels = @($names | Where-Object { $_ -notin $dropped }) + $projectLabel
    }
}
$missing = @($issues.labels | Where-Object { $_.name -notin $dropped -and $_.name -notin $existing } | Sort-Object name -Unique)
if ($projectLabel -notin $existing) {
    $missing += [pscustomobject]@{ name = $projectLabel; color = '1D76DB'; description = "Issues for $Project" }
}

Write-Host "$Source -> ${Destination}: $($plan.Count) issues"
foreach ($item in $plan) { Write-Host "#$($item.Number) type=$($item.Type) labels=$($item.Labels -join ', ')" }
foreach ($label in $missing) { Write-Host "Create label: $($label.name)" }
if (-not $Apply) {
    Write-Host 'Preview only. Add -Apply to migrate.'
    return
}

foreach ($label in $missing) {
    gh label create $label.name --repo $Destination --color $label.color --description "$($label.description)"
    if ($LASTEXITCODE) { throw "Could not create label $($label.name)." }
}

$plan | ForEach-Object -ThrottleLimit $Concurrency -Parallel {
    $issue = $_
    $source = $using:Source
    $destination = $using:Destination

    function Invoke-Gh([string[]]$Arguments, [string]$Body) {
        for ($attempt = 1; ; $attempt++) {
            $output = if ($Body) { $Body | gh @Arguments 2>&1 } else { gh @Arguments 2>&1 }
            if ($LASTEXITCODE -eq 0) { return $output }
            if ($attempt -eq 4 -or "$output" -notmatch 'rate limit') { throw "$output" }
            Start-Sleep -Seconds (60 * $attempt)
        }
    }

    $url = $null
    try {
        if ($issue.Locked) { $null = Invoke-Gh @('api', '-X', 'DELETE', "repos/$source/issues/$($issue.Number)/lock") }
        $url = Invoke-Gh @('issue', 'transfer', $issue.Number, $destination, '--repo', $source) |
            Where-Object { "$_" -match '^https://' } | Select-Object -Last 1
        $number = "$url".Trim().Split('/')[-1]

        $patch = @{ labels = $issue.Labels }
        if ($issue.Type) { $patch.type = $issue.Type }
        $null = Invoke-Gh @('api', '-X', 'PATCH', "repos/$destination/issues/$number", '--input', '-') ($patch | ConvertTo-Json -Compress)

        if ($issue.Locked) {
            $lock = @('api', '-X', 'PUT', "repos/$destination/issues/$number/lock")
            if ($issue.LockReason) { $lock += @('-f', "lock_reason=$($issue.LockReason)") }
            $null = Invoke-Gh $lock
        }
        "#$($issue.Number) -> $url"
    } catch {
        Write-Warning "#$($issue.Number) failed$(if ($url) { " after moving to $url" }): $_"
    }
}

Write-Host "Done. Rerun to retry anything still in $Source."
