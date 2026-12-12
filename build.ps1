[CmdletBinding()]
param([string]$Jdk, [switch]$Test, [switch]$Run)
$ErrorActionPreference = 'Stop'

function Find-JavaBin {
    if ($Jdk) {
        $candidates = @(Join-Path $Jdk 'bin')
    } else {
        $candidates = @(
            if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin' }
            Get-Command javac.exe -All -ErrorAction SilentlyContinue |
                ForEach-Object { Split-Path $_.Source }
        )
    }
    foreach ($candidate in $candidates) {
        $compiler = Join-Path $candidate 'javac.exe'
        if (!(Test-Path -LiteralPath $compiler) -or
            !(Test-Path -LiteralPath (Join-Path $candidate 'java.exe'))) { continue }
        $version = & $compiler -version
        if ($LASTEXITCODE -eq 0 -and $version -match '^javac (\d+)' -and [int]$Matches[1] -ge 17) {
            Write-Host "Using $version"
            return (Resolve-Path -LiteralPath $candidate).Path
        }
    }
    throw 'JDK 17+ required. Set JAVA_HOME, add a JDK to PATH or pass -Jdk <directory>.'
}

$bin = Find-JavaBin
$build = Join-Path $PSScriptRoot 'build'
[void][IO.Directory]::CreateDirectory($build)
$jar = Join-Path $build 'JavaPaintStudio.jar'
$out = Join-Path $build ([guid]::NewGuid().ToString('N'))
[void][IO.Directory]::CreateDirectory($out)
try {
    $files = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src') -Recurse -File -Filter '*.java' |
        ForEach-Object { $_.FullName })
    & "$bin/javac.exe" --release 17 -encoding UTF-8 -d $out @files
    if ($LASTEXITCODE) { throw 'Compilation failed' }

    # Some JBR distributions include javac without the jar utility.
    if(Test-Path "$bin/jar.exe"){
        & "$bin/jar" --create --file $jar --main-class paint.ui.Main -C $out .
        if($LASTEXITCODE){throw 'Packaging failed'}
    }else{
        $meta=Join-Path $out 'META-INF'
        [void][IO.Directory]::CreateDirectory($meta)
        [IO.File]::WriteAllLines((Join-Path $meta 'MANIFEST.MF'),@('Manifest-Version: 1.0','Main-Class: paint.ui.Main',''),[Text.Encoding]::ASCII)
        Add-Type -AssemblyName System.IO.Compression.FileSystem
        $tmpJar=$out+'.jar'
        $archive=[IO.Compression.ZipFile]::Open($tmpJar,'Create')
        try{
            foreach($file in Get-ChildItem $out -Recurse -File){
                $entry=$file.FullName.Substring($out.Length+1).Replace('\','/')
                [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive,$file.FullName,$entry)
            }
        }finally{$archive.Dispose()}
        Move-Item -Force -LiteralPath $tmpJar -Destination $jar
    }
} finally {
    if ((Split-Path $out) -eq $build -and (Split-Path $out -Leaf) -match '^[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $out -Recurse -Force
    }
}
Write-Host "Built $jar"
if ($Test) {
    & "$bin/java.exe" -ea -cp $jar paint.check.Acceptance $PSScriptRoot
    if ($LASTEXITCODE) { throw 'Acceptance failed' }
}
if ($Run) {
    & "$bin/java.exe" -jar $jar
    if ($LASTEXITCODE) { throw 'Application failed' }
}
