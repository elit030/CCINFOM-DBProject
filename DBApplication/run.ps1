# Compiles and runs the Gym Membership Management CLI.
Set-Location $PSScriptRoot
$src = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $src
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -cp "out;lib/*" gym.Main
