$versions = '1.21.1','1.21.2','1.21.3','1.21.4','1.21.5','1.21.6','1.21.7','1.21.8','1.21.9','1.21.10','1.21.11','26.1','26.1.1','26.1.2','26.2','26.3'
New-Item -ItemType Directory -Force dist | Out-Null
foreach ($mc in $versions) {
	./gradlew clean build "-Pminecraft_version=$mc" --console=plain -q | Out-Null
	if ($LASTEXITCODE -eq 0) {
		Copy-Item "build/libs/discordemojis-*+$mc.jar" dist/
		Write-Host "OK $mc"
	} else {
		Write-Host "FAIL $mc"
	}
}
