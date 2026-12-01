$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$projectRoot = Split-Path $PSScriptRoot -Parent
$manifest = Get-Content (Join-Path $projectRoot 'docs/skill-artwork-2026-12-01.json') -Raw | ConvertFrom-Json
$output = Join-Path $projectRoot 'output/skill-artwork'
$audit = Join-Path $output 'identity-audit'
New-Item -ItemType Directory -Force -Path $audit | Out-Null
$titleFont = [System.Drawing.Font]::new('Arial', 12, [System.Drawing.FontStyle]::Bold)
$smallFont = [System.Drawing.Font]::new('Arial', 9)
try {
    for ($page = 0; $page -lt 5; $page++) {
        $bitmap = [System.Drawing.Bitmap]::new(1080, 1530)
        $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
        try {
            $graphics.Clear([System.Drawing.Color]::FromArgb(235, 231, 220))
            $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
            for ($row = 0; $row -lt 6; $row++) {
                $index = ($page * 6 + $row) * 2
                $id = $manifest.artwork[$index].id -replace '_(ACTION|ABILITY)$', ''
                $y = $row * 255
                $portrait = [System.Drawing.Image]::FromFile((Join-Path $projectRoot "assets/investigator/$id.png"))
                try { $graphics.DrawImage($portrait, 10, ($y + 35), 140, 210) } finally { $portrait.Dispose() }
                $graphics.DrawString($id, $titleFont, [System.Drawing.Brushes]::Black, 10, [single]$y)
                for ($side = 0; $side -lt 2; $side++) {
                    $job = $manifest.artwork[$index + $side]
                    $art = [System.Drawing.Image]::FromFile((Join-Path $projectRoot $job.runtime))
                    try { $graphics.DrawImage($art, (185 + $side * 445), ($y + 40), 435, 211) } finally { $art.Dispose() }
                    $graphics.DrawString($job.name, $titleFont, [System.Drawing.Brushes]::Black, [single](185 + $side * 445), [single]($y + 20))
                }
            }
            $bitmap.Save((Join-Path $audit "after-$($page + 1).jpg"), [System.Drawing.Imaging.ImageFormat]::Jpeg)
        } finally { $graphics.Dispose(); $bitmap.Dispose() }
    }
    for ($page = 0; $page -lt 3; $page++) {
        $bitmap = [System.Drawing.Bitmap]::new(1460, 1120)
        $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
        try {
            $graphics.Clear([System.Drawing.Color]::FromArgb(239, 235, 226))
            $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
            for ($i = 0; $i -lt 20; $i++) {
                $job = $manifest.artwork[$page * 20 + $i]
                $x = 12 + ($i % 4) * 362
                $y = 12 + [Math]::Floor($i / 4) * 220
                $art = [System.Drawing.Image]::FromFile((Join-Path $projectRoot $job.runtime))
                try { $graphics.DrawImage($art, [int]$x, [int]$y, 350, 170) } finally { $art.Dispose() }
                $graphics.DrawString($job.name, $titleFont, [System.Drawing.Brushes]::Black, [single]$x, [single]($y + 174))
                $graphics.DrawString($job.id, $smallFont, [System.Drawing.Brushes]::Black, [single]$x, [single]($y + 194))
            }
            $bitmap.Save((Join-Path $output "skills-$($page + 1).jpg"), [System.Drawing.Imaging.ImageFormat]::Jpeg)
        } finally { $graphics.Dispose(); $bitmap.Dispose() }
    }
} finally { $titleFont.Dispose(); $smallFont.Dispose() }
Write-Output 'Refreshed five investigator comparisons and three skill contact sheets.'
