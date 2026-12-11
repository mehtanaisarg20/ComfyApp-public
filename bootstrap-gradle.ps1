$ErrorActionPreference = 'Stop'
$jar = Join-Path $PSScriptRoot 'gradle/wrapper/gradle-wrapper.jar'
$expected = '2DB75C40782F5E8BA1FC278A5574BAB070ADCCB2D21CA5A6E5ED840888448046'
if ((Test-Path -LiteralPath $jar) -and (Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash -eq $expected) { return }
if (Test-Path -LiteralPath $jar) { throw "Existing Gradle wrapper JAR has an unexpected hash: $jar" }
$temp = "$jar.download"
try {
    Invoke-WebRequest -Uri 'https://raw.githubusercontent.com/gradle/gradle/v8.10.2/gradle/wrapper/gradle-wrapper.jar' -OutFile $temp
    if ((Get-FileHash -LiteralPath $temp -Algorithm SHA256).Hash -ne $expected) { throw 'Gradle wrapper checksum mismatch' }
    Move-Item -LiteralPath $temp -Destination $jar
} finally {
    if (Test-Path -LiteralPath $temp) { Remove-Item -LiteralPath $temp }
}
