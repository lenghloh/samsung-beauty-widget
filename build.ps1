param(
    [string]$Tools="$env:ANDROID_HOME/build-tools/35.0.0",
    [string]$Api="$env:ANDROID_HOME/platforms/android-35/android.jar"
)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$j="$env:JAVA_HOME/bin"
function Invoke-BuildTool($tool) {
    & $tool @args
    if ($LASTEXITCODE) { throw "$tool failed ($LASTEXITCODE)" }
}
$work=".build/$([guid]::NewGuid())"
New-Item -ItemType Directory -Force "$work/classes",'.private' | Out-Null
Copy-Item $Api "$work/android.jar"
$apiJar="$work/android.jar"
Invoke-BuildTool "$Tools/aapt2.exe" compile --dir res -o "$work/res.zip"
Invoke-BuildTool "$Tools/aapt2.exe" link --java "$work/gen" -I $apiJar --manifest AndroidManifest.xml -o "$work/base.apk" "$work/res.zip"
$sources=(Get-ChildItem src,"$work/gen" -Recurse -Filter '*.java').FullName
Invoke-BuildTool "$j/javac.exe" -encoding UTF-8 -source 8 -target 8 -bootclasspath "$apiJar;$Tools/core-lambda-stubs.jar" -d "$work/classes" @sources
[IO.Compression.ZipFile]::CreateFromDirectory("$PWD/$work/classes","$PWD/$work/classes.jar")
Invoke-BuildTool "$j/java.exe" -cp "$Tools/lib/d8.jar" com.android.tools.r8.D8 --min-api 31 --lib $apiJar --output $work "$work/classes.jar"
Push-Location $work
try { Invoke-BuildTool "$Tools/aapt.exe" add base.apk classes.dex } finally { Pop-Location }
Invoke-BuildTool "$Tools/zipalign.exe" -f 4 "$work/base.apk" "$work/aligned.apk"
if (!(Test-Path .private/clock.p12)) {
    $pass=[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
    [IO.File]::WriteAllText("$PWD/.private/clock.pass",$pass)
    Invoke-BuildTool "$j/keytool.exe" -genkeypair -keyalg RSA -keysize 3072 -validity 10000 -keystore .private/clock.p12 '-storepass:file' .private/clock.pass -alias clock -dname CN=BeautyWidget
}
Invoke-BuildTool "$j/java.exe" -jar "$Tools/lib/apksigner.jar" sign --ks .private/clock.p12 --ks-pass file:.private/clock.pass --out "$work/signed.apk" "$work/aligned.apk"
Invoke-BuildTool "$j/java.exe" -jar "$Tools/lib/apksigner.jar" verify --verbose "$work/signed.apk"
Copy-Item "$work/signed.apk" SamsungBeautyWidget.apk -Force
Get-FileHash SamsungBeautyWidget.apk

