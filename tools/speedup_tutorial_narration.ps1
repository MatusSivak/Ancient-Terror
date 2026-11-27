<#
.SYNOPSIS
    Applies pitch-preserving WSOLA time-compression and gentle pause tightening
    to the English tutorial narration clips without altering voice pitch or tone.

.EXAMPLE
    .\tools\speedup_tutorial_narration.ps1 -Speed 1.22 -MaxPauseMs 220
#>
[CmdletBinding()]
param(
    [double]$Speed = 1.24,
    [int]$MaxPauseMs = 200,
    [double]$TargetSpeechRmsDb = -12.5,
    [ValidateSet("ogg", "wav")]
    [string]$Format = "ogg",
    [double]$OggQuality = 3.0
)

$ErrorActionPreference = "Stop"

$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$AssetDir = Join-Path $RepoRoot "assets\sounds\tutorial\en"
$BackupDir = Join-Path $RepoRoot "source_assets\sounds\tutorial\en_1x"

if (-not (Test-Path $BackupDir)) {
    New-Item -ItemType Directory -Force -Path $BackupDir | Out-Null
    Copy-Item (Join-Path $AssetDir "*.wav") $BackupDir
    Write-Host "Backed up original 1.0x clean clips -> $BackupDir"
}

Add-Type -TypeDefinition @"
using System;
using System.IO;
using System.Collections.Generic;

public static class WsolaSpeechProcessor {
    public static double ProcessFile(string inputPath, string outputPath, double speed, int maxPauseMs, double targetSpeechRmsDb) {
        byte[] raw = File.ReadAllBytes(inputPath);
        int channels = BitConverter.ToInt16(raw, 22);
        int sr = BitConverter.ToInt32(raw, 24);
        int totalFrames = (raw.Length - 44) / (channels * 2);
        double[] mono = new double[totalFrames];
        for (int i = 0; i < totalFrames; i++) {
            mono[i] = BitConverter.ToInt16(raw, 44 + i * channels * 2);
        }

        // Step 1: Gently tighten long interior silence gaps (> maxPauseMs) while keeping natural breaths.
        double[] tightened = TightenPauses(mono, sr, maxPauseMs);

        // Step 2: Pitch-preserving WSOLA time compression (exact pitch & timbre preserved).
        double[] stretched = WsolaTimeScale(tightened, sr, speed);

        // Step 3: Broadcast voiceover leveling (active-speech RMS targeting + smooth envelope compressor + -0.5 dBFS limiter).
        double[] leveled = LevelVoice(stretched, sr, targetSpeechRmsDb);

        int n = leveled.Length;
        int fade = Math.Min(n / 6, Math.Max(1, sr * 15 / 1000));
        short[] outS = new short[n];
        for (int i = 0; i < n; i++) {
            double env = 1.0;
            if (i < fade) env = (double)i / fade;
            else if (i >= n - fade) env = (double)(n - 1 - i) / fade;
            double v = leveled[i] * env;
            outS[i] = (short)Math.Round(Math.Max(-32768.0, Math.Min(32767.0, v)));
        }

        WriteWav(outputPath, outS, 1, sr);
        return n / (double)sr;
    }

    private static double[] LevelVoice(double[] x, int sr, double targetRmsDb) {
        int n = x.Length;
        double[] y = new double[n];
        // Normalize to [-1, 1]
        for (int i = 0; i < n; i++) y[i] = x[i] / 32768.0;

        // First compute active-speech RMS (only windows above -38 dBFS) and apply makeup gain.
        double activeSumSq = 0;
        int activeCount = 0;
        int win = Math.Max(1, sr / 100);
        for (int start = 0; start + win <= n; start += win) {
            double s2 = 0;
            for (int i = 0; i < win; i++) s2 += y[start + i] * y[start + i];
            double wRms = Math.Sqrt(s2 / win);
            if (wRms > 0.0125) { // > -38 dBFS
                activeSumSq += s2;
                activeCount += win;
            }
        }
        double activeRms = activeCount > 0 ? Math.Sqrt(activeSumSq / activeCount) : 0.1;
        double targetRms = Math.Pow(10.0, targetRmsDb / 20.0);
        double preGain = Math.Min(6.0, Math.Max(0.5, targetRms / Math.Max(activeRms, 1e-4)));
        for (int i = 0; i < n; i++) y[i] *= preGain;

        // Smooth RMS-envelope compressor (threshold -14 dBFS, 3.2:1 ratio, 8ms attack, 100ms release)
        // lifts whispered/dark phrases evenly without distortion.
        double threshold = Math.Pow(10.0, -14.0 / 20.0);
        double ratio = 3.2;
        double atk = Math.Exp(-1.0 / (sr * 0.008));
        double rel = Math.Exp(-1.0 / (sr * 0.100));
        double env = 0.0;
        for (int i = 0; i < n; i++) {
            double a = Math.Abs(y[i]);
            env = (a > env) ? (atk * env + (1.0 - atk) * a) : (rel * env + (1.0 - rel) * a);
            double gr = 1.0;
            if (env > threshold) {
                double overDb = 20.0 * Math.Log10(env / threshold);
                double reducedDb = overDb * (1.0 / ratio - 1.0);
                gr = Math.Pow(10.0, reducedDb / 20.0);
            }
            y[i] *= gr;
        }

        // Re-measure active RMS after compression to land cleanly on targetRmsDb, then soft-limit at -0.5 dBFS.
        activeSumSq = 0; activeCount = 0;
        for (int start = 0; start + win <= n; start += win) {
            double s2 = 0;
            for (int i = 0; i < win; i++) s2 += y[start + i] * y[start + i];
            if (Math.Sqrt(s2 / win) > 0.0125) { activeSumSq += s2; activeCount += win; }
        }
        double postRms = activeCount > 0 ? Math.Sqrt(activeSumSq / activeCount) : targetRms;
        double makeup = Math.Min(3.5, targetRms / Math.Max(postRms, 1e-4));
        double ceiling = Math.Pow(10.0, -0.5 / 20.0); // ~0.944
        double knee = 0.80;
        double[] outBuf = new double[n];
        for (int i = 0; i < n; i++) {
            double v = y[i] * makeup;
            double av = Math.Abs(v);
            if (av > knee) {
                double excess = (av - knee) / (ceiling - knee);
                double limited = knee + (ceiling - knee) * Math.Tanh(excess);
                v = Math.Sign(v) * limited;
            }
            outBuf[i] = v * 32767.0;
        }
        return outBuf;
    }

    private static double[] TightenPauses(double[] x, int sr, int maxPauseMs) {
        if (maxPauseMs <= 0) return x;
        int win = sr / 100; // 10ms
        int numWins = x.Length / win;
        if (numWins < 10) return x;

        bool[] silent = new bool[numWins];
        for (int w = 0; w < numWins; w++) {
            double s2 = 0;
            for (int i = 0; i < win; i++) { double v = x[w * win + i]; s2 += v * v; }
            silent[w] = Math.Sqrt(s2 / win) < 200.0;
        }

        int maxSilWins = Math.Max(10, maxPauseMs / 10);
        int xfade = Math.Max(1, sr * 15 / 1000);
        var outList = new List<double>(x.Length);

        int wIdx = 0;
        while (wIdx < numWins) {
            if (!silent[wIdx]) {
                int s = wIdx * win;
                for (int i = 0; i < win; i++) outList.Add(x[s + i]);
                wIdx++;
                continue;
            }
            int gStart = wIdx;
            while (wIdx < numWins && silent[wIdx]) wIdx++;
            int gLen = wIdx - gStart;
            bool isEdge = (gStart == 0 || wIdx == numWins);

            if (isEdge || gLen <= maxSilWins) {
                int s = gStart * win;
                int e = wIdx * win;
                for (int i = s; i < e; i++) outList.Add(x[i]);
            } else {
                // Keep first half + last half of maxPauseMs with smooth crossfade across the splice.
                int keepSamples = maxSilWins * win;
                int half = keepSamples / 2;
                int sStart = gStart * win;
                int sEnd = wIdx * win;
                for (int i = 0; i < half; i++) outList.Add(x[sStart + i]);
                int spliceStart = outList.Count - Math.Min(xfade, half);
                int tailStart = sEnd - half;
                int actualFade = Math.Min(xfade, half);
                for (int i = 0; i < actualFade; i++) {
                    double t = (double)i / actualFade;
                    outList[spliceStart + i] = outList[spliceStart + i] * (1.0 - t) + x[tailStart + i] * t;
                }
                for (int i = actualFade; i < half; i++) outList.Add(x[tailStart + i]);
            }
        }
        int remStart = numWins * win;
        for (int i = remStart; i < x.Length; i++) outList.Add(x[i]);
        return outList.ToArray();
    }

    private static double[] WsolaTimeScale(double[] x, int sr, double speed) {
        if (Math.Abs(speed - 1.0) < 0.005) return x;
        // 32ms Hann window, 16ms synthesis hop (50% overlap), +/-12ms phase-alignment search
        int winLen = (int)(sr * 0.032);
        if ((winLen & 1) == 1) winLen++;
        int hs = winLen / 2;
        int search = (int)(sr * 0.012);

        double[] hann = new double[winLen];
        for (int i = 0; i < winLen; i++) {
            hann[i] = 0.5 * (1.0 - Math.Cos(2.0 * Math.PI * i / (winLen - 1)));
        }

        int outLen = Math.Max(winLen, (int)Math.Ceiling(x.Length / speed) + winLen);
        double[] y = new double[outLen];
        double[] norm = new double[outLen];

        // Copy first frame
        int prevAnalPos = 0;
        for (int i = 0; i < winLen && i < x.Length; i++) {
            y[i] += x[i] * hann[i];
            norm[i] += hann[i];
        }

        int outPos = hs;
        int frameIdx = 1;
        while (true) {
            int idealAnal = (int)Math.Round(frameIdx * hs * speed);
            if (idealAnal + winLen >= x.Length) break;

            // Natural continuation reference from previous chosen analysis window
            int natRef = prevAnalPos + hs;
            int bestPos = idealAnal;
            if (natRef + hs < x.Length) {
                int lo = Math.Max(0, idealAnal - search);
                int hi = Math.Min(x.Length - winLen - 1, idealAnal + search);
                double bestCorr = double.NegativeInfinity;
                // Step by 2 samples for speed, then refine +/-2 around winner
                for (int cand = lo; cand <= hi; cand += 2) {
                    double dot = 0, eA = 1e-9, eB = 1e-9;
                    for (int k = 0; k < hs; k += 2) {
                        double a = x[natRef + k];
                        double b = x[cand + k];
                        dot += a * b;
                        eA += a * a;
                        eB += b * b;
                    }
                    double corr = dot / Math.Sqrt(eA * eB);
                    if (corr > bestCorr) { bestCorr = corr; bestPos = cand; }
                }
                int rLo = Math.Max(lo, bestPos - 2);
                int rHi = Math.Min(hi, bestPos + 2);
                for (int cand = rLo; cand <= rHi; cand++) {
                    double dot = 0, eA = 1e-9, eB = 1e-9;
                    for (int k = 0; k < hs; k++) {
                        double a = x[natRef + k];
                        double b = x[cand + k];
                        dot += a * b;
                        eA += a * a;
                        eB += b * b;
                    }
                    double corr = dot / Math.Sqrt(eA * eB);
                    if (corr > bestCorr) { bestCorr = corr; bestPos = cand; }
                }
            }

            for (int i = 0; i < winLen; i++) {
                y[outPos + i] += x[bestPos + i] * hann[i];
                norm[outPos + i] += hann[i];
            }

            prevAnalPos = bestPos;
            outPos += hs;
            frameIdx++;
            if (outPos + winLen >= outLen) break;
        }

        int finalLen = Math.Min(outLen, outPos + hs);
        double[] res = new double[finalLen];
        for (int i = 0; i < finalLen; i++) {
            res[i] = norm[i] > 1e-6 ? y[i] / norm[i] : 0.0;
        }
        return res;
    }

    private static void WriteWav(string path, short[] outS, int channels, int sr) {
        int bytes = outS.Length * 2;
        using (var fs = new FileStream(path, FileMode.Create, FileAccess.Write))
        using (var bw = new BinaryWriter(fs)) {
            bw.Write(new char[] { 'R', 'I', 'F', 'F' }); bw.Write(36 + bytes);
            bw.Write(new char[] { 'W', 'A', 'V', 'E' }); bw.Write(new char[] { 'f', 'm', 't', ' ' });
            bw.Write(16); bw.Write((short)1); bw.Write((short)channels); bw.Write(sr);
            bw.Write(sr * channels * 2); bw.Write((short)(channels * 2)); bw.Write((short)16);
            bw.Write(new char[] { 'd', 'a', 't', 'a' }); bw.Write(bytes);
            byte[] pcm = new byte[bytes]; Buffer.BlockCopy(outS, 0, pcm, 0, bytes); bw.Write(pcm);
        }
    }
}
"@

$ffmpegExe = $null
if ($Format -eq "ogg") {
    $cmd = Get-Command ffmpeg -ErrorAction SilentlyContinue
    if ($cmd) { $ffmpegExe = $cmd.Source }
    if (-not $ffmpegExe) {
        $ffmpegExe = Get-ChildItem -Recurse "$env:LOCALAPPDATA\Microsoft\WinGet\Packages" -Filter "ffmpeg.exe" -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
    }
    if (-not $ffmpegExe) {
        throw "ffmpeg not found on PATH or WinGet packages; pass -Format wav or install ffmpeg."
    }
}

$totalBefore = 0.0
$totalAfter = 0.0
$files = Get-ChildItem $BackupDir -Filter "*.wav" | Sort-Object Name
foreach ($f in $files) {
    $beforeDur = ($f.Length - 44) / 48000.0
    if ($Format -eq "ogg") {
        $tmpWav = Join-Path $AssetDir ($f.BaseName + ".tmp.wav")
        $outOgg = Join-Path $AssetDir ($f.BaseName + ".ogg")
        $afterDur = [WsolaSpeechProcessor]::ProcessFile($f.FullName, $tmpWav, $Speed, $MaxPauseMs, $TargetSpeechRmsDb)
        & $ffmpegExe -y -loglevel error -i $tmpWav -c:a libvorbis -q:a $OggQuality $outOgg
        if ($LASTEXITCODE -ne 0) { throw "ffmpeg failed encoding $outOgg" }
        Remove-Item $tmpWav -Force
        $oldWav = Join-Path $AssetDir $f.Name
        if (Test-Path $oldWav) { Remove-Item $oldWav -Force }
    } else {
        $outPath = Join-Path $AssetDir $f.Name
        $afterDur = [WsolaSpeechProcessor]::ProcessFile($f.FullName, $outPath, $Speed, $MaxPauseMs, $TargetSpeechRmsDb)
    }
    $totalBefore += $beforeDur
    $totalAfter += $afterDur
}
$ext = "*.$Format"
$mb = ((Get-ChildItem $AssetDir -Filter $ext | Measure-Object Length -Sum).Sum) / 1MB
$ffprobeExe = if ($ffmpegExe) { Join-Path (Split-Path $ffmpegExe -Parent) "ffprobe.exe" } else { $null }
if ($ffprobeExe -and (Test-Path $ffprobeExe)) {
    $durLines = @()
    foreach ($clip in Get-ChildItem $AssetDir -Filter $ext | Sort-Object Name) {
        $d = [double](& $ffprobeExe -v error -show_entries format=duration -of default=nw=1:nk=1 $clip.FullName)
        $durLines += ("{0}={1}" -f $clip.BaseName, [string]::Format([Globalization.CultureInfo]::InvariantCulture, "{0:F2}", $d))
    }
    [IO.File]::WriteAllLines((Join-Path $AssetDir "durations.properties"), $durLines, [Text.Encoding]::UTF8)
}
Write-Host ("Processed {0} clips as {1} at {2:N2}x (max pause {3}ms, target {4:N1} dBFS RMS): {5:N1}s -> {6:N1}s ({7:N2} MB)" -f $files.Count, $Format.ToUpper(), $Speed, $MaxPauseMs, $TargetSpeechRmsDb, $totalBefore, $totalAfter, $mb)
