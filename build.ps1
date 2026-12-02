param([ValidateSet('forge-1.20.1','neoforge-1.21.1','all')][string]$Target='all', [switch]$Offline)
$ErrorActionPreference='Stop'
foreach($version in 'forge-1.20.1','neoforge-1.21.1'){
    if($Target -ne 'all' -and $Target -ne $version){continue}
    Push-Location "$PSScriptRoot/versions/$version"
    try {
        $task = if($version -eq 'forge-1.20.1'){@('build','jarJar')}else{'jar'}
        $arguments = @($task)
        if($Offline){$arguments += '--offline'}
        & .\gradlew.bat @arguments
        if($LASTEXITCODE){exit $LASTEXITCODE}
        $destination=New-Item "$PSScriptRoot/dist/$version" -ItemType Directory -Force
        Get-ChildItem build/libs/*.jar -Exclude *-slim.jar | Copy-Item -Destination $destination.FullName
    } finally {Pop-Location}
}
