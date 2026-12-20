#requires -Version 7.3
param(
  [string]$SdkRoot=$env:ANDROID_HOME,
  [string]$ToolsVersion="35.0.0",
  [string]$KeyStore=$env:ANDROID_SIGNING_STORE
)
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
if(!$KeyStore -or !(Test-Path -LiteralPath $KeyStore -PathType Leaf) -or !$env:ANDROID_SIGNING_PASSWORD){
 throw "Set ANDROID_SIGNING_STORE and ANDROID_SIGNING_PASSWORD as shown in README.md"
}
$KeyStore=(Resolve-Path -LiteralPath $KeyStore).Path
Set-Location $PSScriptRoot
if(!$SdkRoot){throw "Set ANDROID_HOME or pass -SdkRoot"}
$b=Resolve-Path "$SdkRoot/build-tools/$ToolsVersion"
$a=Resolve-Path "$SdkRoot/platforms/android-35/android.jar"
$o="out"+[guid]::NewGuid().ToString('N').Substring(0,6)
New-Item -Type Directory $o,"$o/classes" | Out-Null
& "$b/aapt2.exe" compile --dir res -o "$o/res.zip"
& "$b/aapt2.exe" link -I $a --manifest AndroidManifest.xml -o "$o/base.apk" "$o/res.zip" --java "$o"
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -classpath $a -d "$o/classes" (Get-ChildItem java/*.java).FullName "$o/app/flytile/window/R.java"
jar cf "$o/app.jar" -C "$o/classes" .
java -cp "$b/lib/d8.jar" com.android.tools.r8.D8 --min-api 33 --lib $a --output $o "$o/app.jar"
jar uf "$o/base.apk" -C $o classes.dex
& "$b/zipalign.exe" -f 4 "$o/base.apk" "$o/aligned.apk"
java -jar "$b/lib/apksigner.jar" sign --ks $KeyStore --ks-pass env:ANDROID_SIGNING_PASSWORD --out "$o/FlyTile.apk" "$o/aligned.apk"
java -jar "$b/lib/apksigner.jar" verify "$o/FlyTile.apk"
Copy-Item "$o/FlyTile.apk" FlyTile.apk -Force
