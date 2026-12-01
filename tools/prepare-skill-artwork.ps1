param(
    [Parameter(Mandatory = $true)][string] $Source,
    [Parameter(Mandatory = $true)][ValidatePattern('^THE_[A-Z_]+_(ACTION|ABILITY)$')][string] $SkillId
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$projectRoot = Split-Path $PSScriptRoot -Parent
$target = Join-Path $projectRoot "assets/card/skill/$SkillId.jpg"
# Replacing existing skill artwork is explicitly requested.
$sourceImage = [System.Drawing.Bitmap]::new($Source)
$result = [System.Drawing.Bitmap]::new(700, 340)
try {
    $graphics = [System.Drawing.Graphics]::FromImage($result)
    $attributes = [System.Drawing.Imaging.ImageAttributes]::new()
    try {
        $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
        $attributes.SetWrapMode([System.Drawing.Drawing2D.WrapMode]::TileFlipXY)
        $scale = [Math]::Max(700 / $sourceImage.Width, 340 / $sourceImage.Height)
        $cropWidth = 700 / $scale
        $cropHeight = 340 / $scale
        $destination = [System.Drawing.Rectangle]::new(0, 0, 700, 340)
        $graphics.DrawImage($sourceImage, $destination, [single](($sourceImage.Width - $cropWidth) / 2), [single](($sourceImage.Height - $cropHeight) / 2), [single]$cropWidth, [single]$cropHeight, [System.Drawing.GraphicsUnit]::Pixel, $attributes)
    } finally { $attributes.Dispose(); $graphics.Dispose() }
    $codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object MimeType -eq 'image/jpeg'
    $parameters = [System.Drawing.Imaging.EncoderParameters]::new(1)
    try {
        $parameters.Param[0] = [System.Drawing.Imaging.EncoderParameter]::new([System.Drawing.Imaging.Encoder]::Quality, [long]88)
        $result.Save($target, $codec, $parameters)
    } finally { $parameters.Dispose() }
} finally { $sourceImage.Dispose(); $result.Dispose() }
$saved = [System.Drawing.Bitmap]::new($target)
try {
    if ($saved.Width -ne 700 -or $saved.Height -ne 340) { throw "Incorrect dimensions: $SkillId" }
} finally { $saved.Dispose() }
Write-Output "$SkillId : 700x340, $((Get-Item -LiteralPath $target).Length) bytes"
