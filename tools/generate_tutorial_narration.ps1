<#
.SYNOPSIS
    Generates English tutorial narration clips in a deep 1920s noir investigator voice
    using Gemini 3.8 Flash TTS + Voice Design (REST API).

.EXAMPLE
    $env:GEMINI_API_KEY = "AIza..."
    .\tools\generate_tutorial_narration.ps1 -PreviewOnly

.EXAMPLE
    .\tools\generate_tutorial_narration.ps1
#>
[CmdletBinding()]
param(
    [string]$ApiKey = "",
    [switch]$PreviewOnly,
    [switch]$Force,
    [switch]$RecreateVoice,
    [string]$OnlyKey = "",
    [string]$Model = "gemini-3.8-flash-tts",
    [int]$BatchSize = 1
)

$ErrorActionPreference = "Stop"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

if (-not $ApiKey) { $ApiKey = $env:GEMINI_API_KEY }
if (-not $ApiKey) { $ApiKey = [Environment]::GetEnvironmentVariable("GEMINI_API_KEY", "User") }
if (-not $ApiKey) { $ApiKey = [Environment]::GetEnvironmentVariable("GEMINI_API_KEY", "Machine") }
if (-not $ApiKey) {
    throw "GEMINI_API_KEY is not set. Pass -ApiKey or set `$env:GEMINI_API_KEY first."
}

$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$UiPropsPath = Join-Path $RepoRoot "core\view\view-impl\src\main\resources\i18n\ui.properties"
$SourceDir = Join-Path $RepoRoot "source_assets\sounds\tutorial\en"
$VoiceProfilePath = Join-Path $RepoRoot "source_assets\sounds\tutorial\voice_profile.json"
$VoicePreviewPath = Join-Path $RepoRoot "source_assets\sounds\tutorial\voice_preview.wav"
$AssetDir = Join-Path $RepoRoot "assets\sounds\tutorial\en"

New-Item -ItemType Directory -Force -Path $SourceDir | Out-Null
New-Item -ItemType Directory -Force -Path $AssetDir | Out-Null

# Permanent vocal identity (Voice Design)
$VoiceDisplayName = "Ancient Terror 1920s Noir Investigator"
$VoiceDesignPrompt = "A deep, gravelly baritone male private investigator in his late 40s with a classic 1920s mid-Atlantic American accent, weathered and resonant, speaking with unhurried poise and quiet noir mystery."

# Situational acting cues per tutorial key (keeps the same voice, varies emotion per scene)
$StyleByKey = @{
    "tutorial.intro.welcome"                          = "warm yet mysterious, unhurried 1920s noir narrator welcoming a new investigator"
    "tutorial.intro.preventAncientOne"                = "ominous and hushed, grave warning of cosmic dread"
    "tutorial.intro.openAncientOneInfo"               = "calm, guiding, quiet noir intrigue"
    "tutorial.ancientOne.azathothIntro"               = "dark, hushed awe and foreboding"
    "tutorial.ancientOne.solveMysteries"              = "measured, serious, resolute"
    "tutorial.ancientOne.viewMystery"                 = "calm, guiding, conspiratorial"
    "tutorial.mystery.tunguskaObjective"              = "focused, investigative, noir briefing tone"
    "tutorial.mystery.needClues"                      = "thoughtful, inquisitive, calm"
    "tutorial.investigator.checkSpecial"              = "calm, observant, guiding"
    "tutorial.investigator.spyGainClue"               = "knowing, understated, investigative"
    "tutorial.actionPhase.start"                      = "steady, authoritative, clear briefing"
    "tutorial.actionPhase.firstAction"                = "calm, instructive, poised"
    "tutorial.actionPhase.needSecondClue"             = "thoughtful, quietly pressing onward"
    "tutorial.actionPhase.secondClueLocation"         = "subtle discovery, intrigued and hushed"
    "tutorial.actionPhase.secondActionTravel"         = "steady, guiding, measured"
    "tutorial.actionPhase.travelIstanbul"             = "clear, calm, noir travel briefing"
    "tutorial.actionPhase.noActionsLeft"              = "matter-of-fact, calm pause"
    "tutorial.actionPhase.encounterIncoming"          = "rising tension, hushed anticipation"
    "tutorial.encounterPhase.fightMonsters"           = "serious, tense, cautionary"
    "tutorial.encounterPhase.prepareManiac"           = "tense, focused, quietly urgent"
    "tutorial.encounterPhase.monsterHorrorDamage"     = "steady, grave, sharp tactical briefing"
    "tutorial.encounterPhase.goodJob"                 = "approving, warm gravelly relief"
    "tutorial.encounterPhase.istanbulGate"            = "amused, dry 1920s noir wit, impressed chuckle"
    "tutorial.encounterPhase.istanbulCity"            = "dry, deadpan 1920s noir humor, wry sympathy"
    "tutorial.encounterPhase.istanbulLocation"        = "knowing, wry 1920s noir approval, amused"
    "tutorial.encounterPhase.istanbulSkip"            = "amused, dry 1920s noir approval, wry smile"
    "tutorial.encounterPhase.finished"                = "ominous anticipation, lowering voice"
    "tutorial.mythosPhase.survivedGateOpened"         = "relieved yet wary, cautionary warning"
    "tutorial.mythosPhase.newRound"                   = "steady, renewed resolve"
    "tutorial.actionPhase2.travelPyramids"            = "clear, guiding, investigative"
    "tutorial.actionPhase2.executeFocus"              = "calm, deliberate, tactical"
    "tutorial.actionPhase2.focusToken"                = "reassuring, knowing, measured"
    "tutorial.encounterPhase2.researchClue"           = "curious, hushed noir investigation"
    "tutorial.encounterPhase2.extraClues"             = "pleased, understated approval, then wary"
    "tutorial.actionPhase3.finishMystery"             = "determined, focused, building momentum"
    "tutorial.actionPhase3.clickReserve"              = "resourceful, clever noir tip"
    "tutorial.actionPhase3.obtainCharterFlight"       = "intrigued, confident, decisive"
    "tutorial.actionPhase3.buyCharterFlight"          = "clear, brisk, guiding"
    "tutorial.actionPhase3.tunguskaArrival"           = "atmospheric, hushed wonder and eerie stillness"
    "tutorial.encounterPhase3.useObservation"         = "tense, investigative focus"
    "tutorial.encounterPhase3.discoveredMeteorite"    = "quiet triumph and eerie awe"
    "tutorial.encounterPhase3.mysteryResolvesNextMythos" = "steady, grave, wrapping up the case"
    "tutorial.outro.congratulations"                  = "warm, proud, classic noir sign-off"
    "tutorial.outro.fieldNotes"                       = "practical, veteran 1920s noir mentor passing down final field advice"
    "tutorial.outro.readyQuestion"                    = "inviting, mysterious, lingering challenge"
    "tutorial.mysteryEncounter.veryUnsuccessfulRoll"  = "empathetic, wry noir calm under pressure"
    "tutorial.mysteryEncounter.checkInvestigatorPassive" = "knowing, tactical, guiding"
    "tutorial.mysteryEncounter.sacrificeClueReroll"   = "confident, decisive, turning the tide"
    "tutorial.research.noSuccessUseFocus"             = "encouraging, calm under pressure"
}

$PreviewKeys = @(
    "tutorial.intro.welcome",
    "tutorial.ancientOne.azathothIntro",
    "tutorial.actionPhase3.tunguskaArrival"
)

function Invoke-GeminiJson {
    param(
        [string]$Uri,
        [hashtable]$BodyObj,
        [int]$MaxRetries = 4
    )
    $json = $BodyObj | ConvertTo-Json -Depth 12 -Compress
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
    $headers = @{
        "x-goog-api-key" = $ApiKey
        "Content-Type"   = "application/json; charset=utf-8"
    }
    for ($attempt = 1; $attempt -le $MaxRetries; $attempt++) {
        try {
            return Invoke-RestMethod -Uri $Uri -Method Post -Headers $headers -Body $bytes -TimeoutSec 120
        } catch {
            $status = $null
            if ($_.Exception.Response -and $_.Exception.Response.StatusCode) {
                $status = [int]$_.Exception.Response.StatusCode
            }
            $detail = ""
            if ($_.Exception.Response) {
                try {
                    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
                    $detail = $reader.ReadToEnd()
                } catch {}
            }
            if (($status -eq 429 -or $status -ge 500 -or $null -eq $status) -and $attempt -lt $MaxRetries) {
                $waitSec = [math]::Pow(2, $attempt) * 2
                Write-Warning "Transient error (HTTP $status) on attempt $attempt/$MaxRetries. Retrying in ${waitSec}s..."
                Start-Sleep -Seconds $waitSec
                continue
            }
            throw "Gemini API request failed (HTTP $status): $($_.Exception.Message) $detail"
        }
    }
}

# Pure .NET PCM16 WAV trimmer + normalizer (no ffmpeg required)
Add-Type -TypeDefinition @"
using System;
using System.IO;

public static class WavPostProcessor {
    public static void TrimAndNormalize(string inputPath, string outputPath, double targetPeakDb, int padStartMs, int padEndMs) {
        byte[] raw = File.ReadAllBytes(inputPath);
        if (raw.Length < 44 || raw[0] != 'R' || raw[1] != 'I' || raw[2] != 'F' || raw[3] != 'F') {
            File.Copy(inputPath, outputPath, true);
            return;
        }
        int channels = 1, sampleRate = 24000, bitsPerSample = 16;
        int dataOffset = -1, dataSize = 0;
        int pos = 12;
        while (pos + 8 <= raw.Length) {
            string chunkId = System.Text.Encoding.ASCII.GetString(raw, pos, 4);
            int chunkSize = BitConverter.ToInt32(raw, pos + 4);
            if (chunkId == "fmt " && pos + 24 <= raw.Length) {
                channels = BitConverter.ToInt16(raw, pos + 10);
                sampleRate = BitConverter.ToInt32(raw, pos + 12);
                bitsPerSample = BitConverter.ToInt16(raw, pos + 22);
            } else if (chunkId == "data") {
                dataOffset = pos + 8;
                dataSize = Math.Min(chunkSize, raw.Length - dataOffset);
                break;
            }
            pos += 8 + chunkSize + (chunkSize & 1);
        }
        if (dataOffset < 0 || bitsPerSample != 16 || channels < 1) {
            File.Copy(inputPath, outputPath, true);
            return;
        }

        int frameBytes = channels * 2;
        int totalFrames = dataSize / frameBytes;
        short[] samples = new short[totalFrames * channels];
        Buffer.BlockCopy(raw, dataOffset, samples, 0, totalFrames * frameBytes);

        // Find non-silent bounds (-42 dBFS threshold)
        int threshold = 260;
        int firstFrame = 0;
        while (firstFrame < totalFrames) {
            int maxAbs = 0;
            for (int c = 0; c < channels; c++) maxAbs = Math.Max(maxAbs, Math.Abs((int)samples[firstFrame * channels + c]));
            if (maxAbs >= threshold) break;
            firstFrame++;
        }
        int lastFrame = totalFrames - 1;
        while (lastFrame > firstFrame) {
            int maxAbs = 0;
            for (int c = 0; c < channels; c++) maxAbs = Math.Max(maxAbs, Math.Abs((int)samples[lastFrame * channels + c]));
            if (maxAbs >= threshold) break;
            lastFrame--;
        }
        if (firstFrame >= lastFrame) {
            firstFrame = 0;
            lastFrame = Math.Max(0, totalFrames - 1);
        }

        int padStart = (int)((long)sampleRate * padStartMs / 1000);
        int padEnd = (int)((long)sampleRate * padEndMs / 1000);
        int start = Math.Max(0, firstFrame - padStart);
        int end = Math.Min(totalFrames - 1, lastFrame + padEnd);
        int outFrames = Math.Max(1, end - start + 1);

        int peak = 1;
        for (int f = start; f <= end; f++) {
            for (int c = 0; c < channels; c++) {
                int a = Math.Abs((int)samples[f * channels + c]);
                if (a > peak) peak = a;
            }
        }
        double targetPeak = 32767.0 * Math.Pow(10.0, targetPeakDb / 20.0);
        double gain = Math.Min(2.5, targetPeak / peak);

        // Gentle 12ms fade-in/out to prevent clicks
        int fadeFrames = Math.Min(outFrames / 4, Math.Max(1, sampleRate * 12 / 1000));
        short[] outSamples = new short[outFrames * channels];
        for (int i = 0; i < outFrames; i++) {
            double env = 1.0;
            if (i < fadeFrames) env = (double)i / fadeFrames;
            else if (i >= outFrames - fadeFrames) env = (double)(outFrames - 1 - i) / fadeFrames;
            for (int c = 0; c < channels; c++) {
                double v = samples[(start + i) * channels + c] * gain * env;
                if (v > 32767.0) v = 32767.0;
                if (v < -32768.0) v = -32768.0;
                outSamples[i * channels + c] = (short)Math.Round(v);
            }
        }

        int outDataBytes = outFrames * frameBytes;
        WriteWav(outputPath, outSamples, channels, sampleRate);
    }

    public static void SplitAndNormalize(string inputPath, string[] outputPaths, double targetPeakDb, int padStartMs, int padEndMs) {
        int channels, sampleRate;
        short[] samples = ReadPcm16(inputPath, out channels, out sampleRate);
        int totalFrames = samples.Length / channels;
        int count = outputPaths.Length;
        if (count == 1) {
            TrimAndNormalize(inputPath, outputPaths[0], targetPeakDb, padStartMs, padEndMs);
            return;
        }

        // Compute 10ms RMS window energy to locate inter-line <long pause> gaps reliably.
        int win = Math.Max(1, sampleRate / 100);
        int numWins = totalFrames / win;
        bool[] silent = new bool[numWins];
        for (int w = 0; w < numWins; w++) {
            double sumSq = 0;
            int baseIdx = w * win * channels;
            for (int i = 0; i < win * channels; i++) {
                double s = samples[baseIdx + i];
                sumSq += s * s;
            }
            double rms = Math.Sqrt(sumSq / (win * channels));
            silent[w] = rms < 220.0;
        }

        // Collect all interior silent runs (ignore leading and trailing silence).
        int firstSpeech = 0;
        while (firstSpeech < numWins && silent[firstSpeech]) firstSpeech++;
        int lastSpeech = numWins - 1;
        while (lastSpeech > firstSpeech && silent[lastSpeech]) lastSpeech--;

        var gaps = new System.Collections.Generic.List<int[]>(); // [startWin, endWin, length]
        int idx = firstSpeech;
        while (idx <= lastSpeech) {
            if (!silent[idx]) { idx++; continue; }
            int gStart = idx;
            while (idx <= lastSpeech && silent[idx]) idx++;
            int gEnd = idx - 1;
            int gLen = gEnd - gStart + 1;
            if (gLen >= 25) { // >= 250ms candidate pause
                gaps.Add(new int[] { gStart, gEnd, gLen });
            }
        }

        if (gaps.Count < count - 1) {
            throw new InvalidOperationException("Expected at least " + (count - 1) + " pause gaps, found " + gaps.Count);
        }

        // Select the (count - 1) longest pause gaps, then sort chronologically.
        gaps.Sort((a, b) => b[2].CompareTo(a[2]));
        var chosen = gaps.GetRange(0, count - 1);
        chosen.Sort((a, b) => a[0].CompareTo(b[0]));

        int[] cutFrames = new int[count + 1];
        cutFrames[0] = 0;
        for (int i = 0; i < chosen.Count; i++) {
            int midWin = (chosen[i][0] + chosen[i][1]) / 2;
            cutFrames[i + 1] = midWin * win;
        }
        cutFrames[count] = totalFrames;

        for (int i = 0; i < count; i++) {
            int segStart = cutFrames[i];
            int segEnd = cutFrames[i + 1];
            int segFrames = Math.Max(1, segEnd - segStart);
            short[] seg = new short[segFrames * channels];
            Buffer.BlockCopy(samples, segStart * channels * 2, seg, 0, segFrames * channels * 2);
            string tmp = outputPaths[i] + ".tmp.wav";
            WriteWav(tmp, seg, channels, sampleRate);
            TrimAndNormalize(tmp, outputPaths[i], targetPeakDb, padStartMs, padEndMs);
            File.Delete(tmp);
        }
    }

    private static short[] ReadPcm16(string path, out int channels, out int sampleRate) {
        byte[] raw = File.ReadAllBytes(path);
        channels = 1; sampleRate = 24000;
        int bitsPerSample = 16, dataOffset = -1, dataSize = 0, pos = 12;
        while (pos + 8 <= raw.Length) {
            string chunkId = System.Text.Encoding.ASCII.GetString(raw, pos, 4);
            int chunkSize = BitConverter.ToInt32(raw, pos + 4);
            if (chunkId == "fmt " && pos + 24 <= raw.Length) {
                channels = BitConverter.ToInt16(raw, pos + 10);
                sampleRate = BitConverter.ToInt32(raw, pos + 12);
                bitsPerSample = BitConverter.ToInt16(raw, pos + 22);
            } else if (chunkId == "data") {
                dataOffset = pos + 8;
                dataSize = Math.Min(chunkSize, raw.Length - dataOffset);
                break;
            }
            pos += 8 + chunkSize + (chunkSize & 1);
        }
        if (dataOffset < 0 || bitsPerSample != 16) throw new InvalidOperationException("Unsupported WAV format: " + path);
        short[] samples = new short[dataSize / 2];
        Buffer.BlockCopy(raw, dataOffset, samples, 0, samples.Length * 2);
        return samples;
    }

    private static void WriteWav(string outputPath, short[] outSamples, int channels, int sampleRate) {
        int frameBytes = channels * 2;
        int outDataBytes = outSamples.Length * 2;
        using (var fs = new FileStream(outputPath, FileMode.Create, FileAccess.Write))
        using (var bw = new BinaryWriter(fs)) {
            bw.Write(new char[] { 'R', 'I', 'F', 'F' });
            bw.Write(36 + outDataBytes);
            bw.Write(new char[] { 'W', 'A', 'V', 'E' });
            bw.Write(new char[] { 'f', 'm', 't', ' ' });
            bw.Write(16);
            bw.Write((short)1);
            bw.Write((short)channels);
            bw.Write(sampleRate);
            bw.Write(sampleRate * frameBytes);
            bw.Write((short)frameBytes);
            bw.Write((short)16);
            bw.Write(new char[] { 'd', 'a', 't', 'a' });
            bw.Write(outDataBytes);
            byte[] pcm = new byte[outDataBytes];
            Buffer.BlockCopy(outSamples, 0, pcm, 0, outDataBytes);
            bw.Write(pcm);
        }
    }
}
"@

# 1. Design or load persistent custom 1920s Noir Investigator voice
$voiceId = $null
if ((Test-Path $VoiceProfilePath) -and (-not $RecreateVoice)) {
    $profile = Get-Content -Raw -Encoding UTF8 $VoiceProfilePath | ConvertFrom-Json
    $voiceId = $profile.voice_id
    Write-Host "Reusing designed voice: $voiceId ($($profile.display_name))"
}

if (-not $voiceId) {
    Write-Host "Designing custom voice via Gemini 3.8 Flash TTS Voice Design..."
    $createBody = @{
        store = $true
        voice = @{
            model         = $Model
            type          = "prompted"
            display_name  = $VoiceDisplayName
            gender        = "male"
            language_code = "en-US"
            prompted      = @{
                input = $VoiceDesignPrompt
            }
        }
    }
    $created = Invoke-GeminiJson -Uri "https://generativelanguage.googleapis.com/v1beta/voices" -BodyObj $createBody
    $voiceId = $created.id
    if (-not $voiceId) {
        throw "Voice creation response did not include an id."
    }
    $profileObj = [ordered]@{
        voice_id      = $voiceId
        model         = $Model
        display_name  = $VoiceDisplayName
        language_code = "en-US"
        prompt        = $VoiceDesignPrompt
        created_at    = (Get-Date).ToString("o")
    }
    $profileObj | ConvertTo-Json -Depth 4 | Set-Content -Encoding UTF8 $VoiceProfilePath
    if ($created.sample_audio -and $created.sample_audio.data) {
        [IO.File]::WriteAllBytes($VoicePreviewPath, [Convert]::FromBase64String($created.sample_audio.data))
        Write-Host "Saved voice design preview -> $VoicePreviewPath"
    }
    Write-Host "Created persistent voice ID: $voiceId"
}

# 2. Load narrated tutorial.* entries from ui.properties
$lines = New-Object System.Collections.Specialized.OrderedDictionary
foreach ($rawLine in [IO.File]::ReadAllLines($UiPropsPath, [System.Text.Encoding]::UTF8)) {
    if ($rawLine -match '^(tutorial\.[A-Za-z0-9_.]+)=(.+)$') {
        $k = $Matches[1]
        $v = $Matches[2]
        if ($k.StartsWith("tutorial.hint.") -or $k.StartsWith("tutorial.chapter.") -or $k -eq "tutorial.disabled.notAvailable") {
            continue
        }
        $lines[$k] = $v
    }
}

$targetKeys = @($lines.Keys)
if ($OnlyKey) {
    if (-not $lines.Contains($OnlyKey)) { throw "Key not found in ui.properties: $OnlyKey" }
    $targetKeys = @($OnlyKey)
} elseif ($PreviewOnly) {
    $targetKeys = $PreviewKeys | Where-Object { $lines.Contains($_) }
}

$pendingKeys = @()
$skipped = 0
foreach ($key in $targetKeys) {
    $finalOut = Join-Path $AssetDir "$key.wav"
    $finalOgg = Join-Path $AssetDir "$key.ogg"
    if (((Test-Path $finalOut) -or (Test-Path $finalOgg)) -and (-not $Force) -and (-not $OnlyKey)) {
        $skipped++
        continue
    }
    $pendingKeys += $key
}

Write-Host "Synthesizing $($pendingKeys.Count) pending line(s) (skipped $skipped) using $Model / $voiceId (batch size $BatchSize)..."

$generated = 0
for ($b = 0; $b -lt $pendingKeys.Count; $b += [Math]::Max(1, $BatchSize)) {
    $endIdx = [Math]::Min($pendingKeys.Count - 1, $b + [Math]::Max(1, $BatchSize) - 1)
    $batchKeys = @($pendingKeys[$b..$endIdx])

    if ($batchKeys.Count -eq 1) {
        $key = $batchKeys[0]
        $text = $lines[$key]
        $style = if ($StyleByKey.ContainsKey($key)) { $StyleByKey[$key] } else { "calm, measured 1920s noir investigator" }
        Write-Host ("[{0}/{1}] {2}" -f ($generated + $skipped + 1), $targetKeys.Count, $key)
    } else {
        $text = ($batchKeys | ForEach-Object { $lines[$_] }) -join " <long pause> <long pause> "
        $style = "measured, atmospheric 1920s noir investigator; pause clearly and fully between separate statements"
        Write-Host ("[Batch {0}-{1}/{2}] {3}" -f ($generated + $skipped + 1), ($generated + $skipped + $batchKeys.Count), $targetKeys.Count, ($batchKeys -join ", "))
    }

    $reqBody = @{
        model = $Model
        input = @(
            @{
                type    = "user_input"
                content = @(
                    @{
                        type        = "text"
                        text        = $text
                        annotations = @(
                            @{
                                type  = "speech_metadata"
                                style = $style
                            }
                        )
                    }
                )
            }
        )
        response_format = @{ type = "audio" }
        generation_config = @{
            speech_config = @(
                @{ voice = $voiceId }
            )
        }
    }

    $resp = Invoke-GeminiJson -Uri "https://generativelanguage.googleapis.com/v1beta/interactions" -BodyObj $reqBody

    $audioB64 = $null
    if ($resp.outputs) {
        foreach ($o in $resp.outputs) {
            if ($o.type -eq "audio" -and $o.data) { $audioB64 = $o.data }
        }
    }
    if (-not $audioB64 -and $resp.steps) {
        foreach ($step in $resp.steps) {
            if ($step.type -eq "model_output" -and $step.content) {
                foreach ($c in $step.content) {
                    if ($c.type -eq "audio" -and $c.data) { $audioB64 = $c.data }
                }
            }
        }
    }
    if (-not $audioB64) {
        throw "No audio payload returned for batch: $($batchKeys -join ', ')"
    }

    if ($batchKeys.Count -eq 1) {
        $key = $batchKeys[0]
        $rawOut = Join-Path $SourceDir "$key.wav"
        $finalOut = Join-Path $AssetDir "$key.wav"
        [IO.File]::WriteAllBytes($rawOut, [Convert]::FromBase64String($audioB64))
        [WavPostProcessor]::TrimAndNormalize($rawOut, $finalOut, -1.5, 40, 120)
        $generated++
    } else {
        $batchRaw = Join-Path $SourceDir ("batch_{0}.wav" -f $b)
        [IO.File]::WriteAllBytes($batchRaw, [Convert]::FromBase64String($audioB64))
        $outPaths = [string[]]@($batchKeys | ForEach-Object { Join-Path $AssetDir "$_.wav" })
        [WavPostProcessor]::SplitAndNormalize($batchRaw, $outPaths, -1.5, 40, 120)
        $generated += $batchKeys.Count
    }

    if ($endIdx -lt $pendingKeys.Count - 1) {
        Start-Sleep -Seconds 3
    }
}

$totalBytes = (Get-ChildItem $AssetDir -Filter "*.wav" -ErrorAction SilentlyContinue | Measure-Object -Property Length -Sum).Sum
Write-Host ("Done! Generated: {0}, Skipped: {1}, Total asset size: {2:N2} MB" -f $generated, $skipped, ($totalBytes / 1MB))
