<#
.SYNOPSIS
    OSRS Voice Translator — Local Windows OS Voice Bridge (Free / Offline)
    Developer: CK8

.DESCRIPTION
    Zero-install PowerShell HTTP server listening exclusively on 127.0.0.1:5055.
    Primary engine: Windows 10/11 OneCore SpeechSynthesizer (Windows.Media.SpeechSynthesis)
    with full SSML <prosody pitch="..." rate="..."> support and access to ALL installed
    Windows voices (e.g. Microsoft Daniel [Male pt-BR], Microsoft Maria [Female pt-BR],
    Microsoft David / Mark / Zira [en-US], plus any additional Windows language packs).
    Fallback engine: Classic System.Speech (SAPI5) on older Windows builds.

    Endpoints:
      GET  /health  -> {"status":"ok","engine":"windows-onecore","voices":N}
      GET  /voices  -> JSON list of installed Windows voices
      POST /tts     -> JSON {text, language, voice, gender, archetype, speed, pitch} -> audio/wav
#>
param(
    [int]$Port = 5055
)

Add-Type -AssemblyName System.Speech
Add-Type -AssemblyName System.Security

# Initialize WinRT OneCore SpeechSynthesizer if available (Windows 10/11)
$useOneCore = $false
$oneCoreVoices = @()
$asTaskGeneric = $null

try {
    Add-Type -AssemblyName System.Runtime.WindowsRuntime
    $null = [Windows.Media.SpeechSynthesis.SpeechSynthesizer, Windows.Media.SpeechSynthesis, ContentType=WindowsRuntime]
    $null = [Windows.Storage.Streams.DataReader, Windows.Storage.Streams, ContentType=WindowsRuntime]
    $asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
        $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'
    })[0]
    $oneCoreVoices = @([Windows.Media.SpeechSynthesis.SpeechSynthesizer]::AllVoices)
    if ($oneCoreVoices.Count -gt 0 -and $null -ne $asTaskGeneric) {
        $useOneCore = $true
    }
} catch {
    $useOneCore = $false
}

function Await-WinRT($winRtTask, $resultType) {
    $asTask = $asTaskGeneric.MakeGenericMethod($resultType)
    $netTask = $asTask.Invoke($null, @($winRtTask))
    $netTask.Wait(-1) | Out-Null
    return $netTask.Result
}

$sapiVoices = @()
if (-not $useOneCore) {
    $probeSynth = New-Object System.Speech.Synthesis.SpeechSynthesizer
    $sapiVoices = @($probeSynth.GetInstalledVoices() | Where-Object { $_.Enabled } | ForEach-Object { $_.VoiceInfo })
    $probeSynth.Dispose()
}

$engineName = if ($useOneCore) { "windows-onecore" } else { "windows-sapi" }
$voiceCount = if ($useOneCore) { $oneCoreVoices.Count } else { $sapiVoices.Count }

$listener = New-Object System.Net.HttpListener
$prefix = "http://127.0.0.1:$Port/"
$listener.Prefixes.Add($prefix)
$listener.Start()

Write-Host "===================================================================" -ForegroundColor Cyan
Write-Host "  OSRS Voice Translator - Local Windows Voice Bridge (by CK8)" -ForegroundColor Cyan
Write-Host "  Listening on: $prefix (Loopback only - 100% local & offline)" -ForegroundColor Green
Write-Host "  Engine: $engineName | Voices Available: $voiceCount" -ForegroundColor Yellow
if ($useOneCore) {
    foreach ($v in $oneCoreVoices) {
        Write-Host "    - $($v.DisplayName) [$($v.Language), $($v.Gender)]"
    }
} else {
    foreach ($v in $sapiVoices) {
        Write-Host "    - $($v.Name) [$($v.Culture.Name), $($v.Gender)]"
    }
}
Write-Host "  Press Ctrl+C to stop." -ForegroundColor Gray
Write-Host "===================================================================" -ForegroundColor Cyan

function Resolve-ArchetypeStyle {
    param([string]$Archetype, [string]$GenderHint, [double]$BaseSpeed, [double]$BasePitch)

    $wantGender = if ($GenderHint) { $GenderHint.ToLowerInvariant() } else { "male" }
    $pitchDeltaPct = [int][Math]::Round(($BasePitch - 1.0) * 100.0)
    $rateMult = $BaseSpeed
    $preferAltMale = $false

    switch ($Archetype) {
        "NPC_FEMALE" {
            $wantGender = "female"
            $pitchDeltaPct = [Math]::Max($pitchDeltaPct, 6)
        }
        "NPC_MALE" {
            $wantGender = "male"
            $pitchDeltaPct = [Math]::Min($pitchDeltaPct, -4)
        }
        "PLAYER" {
            $wantGender = "male"
            $preferAltMale = $true
            $pitchDeltaPct = $pitchDeltaPct + 5
            $rateMult = $rateMult * 1.03
        }
        "NARRATOR" {
            $wantGender = "male"
            $pitchDeltaPct = $pitchDeltaPct - 9
            $rateMult = $rateMult * 0.93
        }
        "BOSS" {
            $wantGender = "male"
            $pitchDeltaPct = $pitchDeltaPct - 24
            $rateMult = $rateMult * 0.86
        }
        "CREATURE" {
            $wantGender = "male"
            $pitchDeltaPct = $pitchDeltaPct + 24
            $rateMult = $rateMult * 1.12
        }
        "MAGICAL" {
            $wantGender = "female"
            $pitchDeltaPct = $pitchDeltaPct - 12
            $rateMult = $rateMult * 0.90
        }
    }

    $pitchDeltaPct = [Math]::Max(-35, [Math]::Min(35, $pitchDeltaPct))
    $rateMult = [Math]::Max(0.55, [Math]::Min(1.85, $rateMult))
    return @{
        gender = $wantGender
        preferAltMale = $preferAltMale
        pitchPct = $pitchDeltaPct
        rate = $rateMult
    }
}

function Select-OneCoreVoice {
    param($Voices, [string]$RequestedVoice, [string]$LanguageTag, [string]$GenderHint, [bool]$PreferAltMale)

    if (-not [string]::IsNullOrWhiteSpace($RequestedVoice) -and -not $RequestedVoice.StartsWith("auto-")) {
        $exact = $Voices | Where-Object { $_.DisplayName -like "*$RequestedVoice*" } | Select-Object -First 1
        if ($exact) { return $exact }
    }

    $langPrefix = if ($LanguageTag -and $LanguageTag.Contains("-")) { $LanguageTag.Split("-")[0] } else { $LanguageTag }
    $langMatches = @($Voices | Where-Object {
        $_.Language -ieq $LanguageTag -or $_.Language.StartsWith("$langPrefix-", [System.StringComparison]::OrdinalIgnoreCase) -or $_.Language -ieq $langPrefix
    })

    if ($langMatches.Count -gt 0) {
        if ($GenderHint -ieq "female") {
            $f = @($langMatches | Where-Object { $_.Gender.ToString() -ieq "Female" })
            if ($f.Count -gt 0) { return $f[0] }
        } else {
            $m = @($langMatches | Where-Object { $_.Gender.ToString() -ieq "Male" })
            if ($m.Count -gt 1 -and $PreferAltMale) { return $m[1] }
            if ($m.Count -gt 0) { return $m[0] }
        }
        return $langMatches[0]
    }

    if ($GenderHint -ieq "female") {
        $f = $Voices | Where-Object { $_.Gender.ToString() -ieq "Female" } | Select-Object -First 1
        if ($f) { return $f }
    } else {
        $m = $Voices | Where-Object { $_.Gender.ToString() -ieq "Male" } | Select-Object -First 1
        if ($m) { return $m }
    }
    return $Voices[0]
}

function Select-SapiVoice {
    param($Voices, [string]$RequestedVoice, [string]$LanguageTag, [string]$GenderHint)

    if (-not [string]::IsNullOrWhiteSpace($RequestedVoice) -and -not $RequestedVoice.StartsWith("auto-")) {
        $exact = $Voices | Where-Object { $_.Name -like "*$RequestedVoice*" } | Select-Object -First 1
        if ($exact) { return $exact.Name }
    }
    $langPrefix = if ($LanguageTag -and $LanguageTag.Contains("-")) { $LanguageTag.Split("-")[0] } else { $LanguageTag }
    $langMatches = @($Voices | Where-Object {
        $_.Culture.Name -ieq $LanguageTag -or $_.Culture.TwoLetterISOLanguageName -ieq $langPrefix
    })
    if ($langMatches.Count -gt 0) {
        $gMatch = $langMatches | Where-Object { $_.Gender.ToString() -ieq $GenderHint } | Select-Object -First 1
        if ($gMatch) { return $gMatch.Name }
        return $langMatches[0].Name
    }
    if ($Voices.Count -gt 0) { return $Voices[0].Name }
    return $null
}

try {
    while ($listener.IsListening) {
        $context = $listener.GetContext()
        $req = $context.Request
        $res = $context.Response

        try {
            $path = $req.Url.AbsolutePath.TrimEnd("/")

            if ($req.HttpMethod -eq "GET" -and $path -eq "/health") {
                $json = '{"status":"ok","engine":"' + $engineName + '","voices":' + $voiceCount + '}'
                $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
                $res.ContentType = "application/json; charset=utf-8"
                $res.ContentLength64 = $bytes.Length
                $res.OutputStream.Write($bytes, 0, $bytes.Length)
            }
            elseif ($req.HttpMethod -eq "GET" -and $path -eq "/voices") {
                if ($useOneCore) {
                    $list = @($oneCoreVoices | ForEach-Object {
                        @{ name = $_.DisplayName; culture = $_.Language; gender = $_.Gender.ToString() }
                    })
                } else {
                    $list = @($sapiVoices | ForEach-Object {
                        @{ name = $_.Name; culture = $_.Culture.Name; gender = $_.Gender.ToString() }
                    })
                }
                $json = ($list | ConvertTo-Json -Compress)
                if (-not $json.StartsWith("[")) { $json = "[$json]" }
                $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
                $res.ContentType = "application/json; charset=utf-8"
                $res.ContentLength64 = $bytes.Length
                $res.OutputStream.Write($bytes, 0, $bytes.Length)
            }
            elseif ($req.HttpMethod -eq "POST" -and $path -eq "/tts") {
                $reader = New-Object System.IO.StreamReader($req.InputStream, [System.Text.Encoding]::UTF8)
                $rawBody = $reader.ReadToEnd()
                $reader.Dispose()

                $payload = $rawBody | ConvertFrom-Json
                $text = [string]$payload.text
                if ([string]::IsNullOrWhiteSpace($text)) {
                    $res.StatusCode = 400
                    $errBytes = [System.Text.Encoding]::UTF8.GetBytes('{"error":"Missing text"}')
                    $res.OutputStream.Write($errBytes, 0, $errBytes.Length)
                } else {
                    $langTag = if ($payload.language) { [string]$payload.language } else { "en-US" }
                    $reqVoice = if ($payload.voice) { [string]$payload.voice } else { "" }
                    $gender = if ($payload.gender) { [string]$payload.gender } else { "male" }
                    $archetype = if ($payload.archetype) { [string]$payload.archetype } else { "NPC_MALE" }
                    $speed = if ($payload.speed) { [double]$payload.speed } else { 1.0 }
                    $pitch = if ($payload.pitch) { [double]$payload.pitch } else { 1.0 }

                    $style = Resolve-ArchetypeStyle -Archetype $archetype -GenderHint $gender -BaseSpeed $speed -BasePitch $pitch
                    $wavBytes = $null

                    if ($useOneCore) {
                        $synth = New-Object Windows.Media.SpeechSynthesis.SpeechSynthesizer
                        $stream = $null
                        $dataReader = $null
                        try {
                            $chosen = Select-OneCoreVoice -Voices $oneCoreVoices -RequestedVoice $reqVoice -LanguageTag $langTag -GenderHint $style.gender -PreferAltMale $style.preferAltMale
                            if ($chosen) { $synth.Voice = $chosen }
                            $voiceLang = if ($chosen) { $chosen.Language } else { $langTag }
                            $escaped = [System.Security.SecurityElement]::Escape($text)
                            $pitchStr = if ($style.pitchPct -ge 0) { "+$($style.pitchPct)%" } else { "$($style.pitchPct)%" }
                            $rateStr = [string]::Format([System.Globalization.CultureInfo]::InvariantCulture, "{0:0.00}", $style.rate)
                            $ssml = "<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='$voiceLang'><prosody rate='$rateStr' pitch='$pitchStr'>$escaped</prosody></speak>"
                            $stream = Await-WinRT ($synth.SynthesizeSsmlToStreamAsync($ssml)) ([Windows.Media.SpeechSynthesis.SpeechSynthesisStream])
                            $dataReader = New-Object Windows.Storage.Streams.DataReader($stream.GetInputStreamAt(0))
                            $null = Await-WinRT ($dataReader.LoadAsync([uint32]$stream.Size)) ([uint32])
                            $wavBytes = New-Object byte[] $stream.Size
                            $dataReader.ReadBytes($wavBytes)
                        } finally {
                            if ($dataReader) { $dataReader.Dispose() }
                            if ($stream) { $stream.Dispose() }
                            $synth.Dispose()
                        }
                    } else {
                        $sapiRate = [int][Math]::Round(($style.rate - 1.0) * 6.0)
                        $sapiRate = [Math]::Max(-6, [Math]::Min(6, $sapiRate))
                        $synth = New-Object System.Speech.Synthesis.SpeechSynthesizer
                        $ms = New-Object System.IO.MemoryStream
                        try {
                            $chosenName = Select-SapiVoice -Voices $sapiVoices -RequestedVoice $reqVoice -LanguageTag $langTag -GenderHint $style.gender
                            if ($chosenName) { $synth.SelectVoice($chosenName) }
                            $synth.Rate = $sapiRate
                            $synth.Volume = 100
                            $synth.SetOutputToWaveStream($ms)
                            $synth.Speak($text)
                            $wavBytes = $ms.ToArray()
                        } finally {
                            $synth.Dispose()
                            $ms.Dispose()
                        }
                    }

                    $res.StatusCode = 200
                    $res.ContentType = "audio/wav"
                    $res.ContentLength64 = $wavBytes.Length
                    $res.OutputStream.Write($wavBytes, 0, $wavBytes.Length)
                }
            }
            else {
                $res.StatusCode = 404
            }
        }
        catch {
            Write-Warning "Voice Bridge request error: $($_.Exception.Message)"
            $res.StatusCode = 500
            $errBytes = [System.Text.Encoding]::UTF8.GetBytes('{"error":"synthesis failed"}')
            try { $res.OutputStream.Write($errBytes, 0, $errBytes.Length) } catch {}
        }
        finally {
            try { $res.OutputStream.Close() } catch {}
        }
    }
}
finally {
    $listener.Stop()
    $listener.Close()
}
