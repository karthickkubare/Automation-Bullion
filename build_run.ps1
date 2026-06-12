$content = Get-Content run_main.bat -Raw
$content = $content.Trim()

# Add missing required JARs: log4j, gson, and force the newest commons-io
$content = $content -replace '" Winbull.trade.Main', ';C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-api\2.23.1\log4j-api-2.23.1.jar;C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-core\2.23.1\log4j-core-2.23.1.jar;C:\Users\Logimax\.m2\repository\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar;C:\Users\Logimax\.m2\repository\commons-io\commons-io\2.18.0\commons-io-2.18.0.jar" Winbull.trade.Main'

# Remove all older commons-io versions to avoid conflicts
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.5\\commons-io-2\.5\.jar;', ''
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.6\\commons-io-2\.6\.jar;', ''
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.11\.0\\commons-io-2\.11\.0\.jar;', ''
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.15\.0\\commons-io-2\.15\.0\.jar;', ''
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.15\.1\\commons-io-2\.15\.1\.jar;', ''
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.16\.1\\commons-io-2\.16\.1\.jar;', ''
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.20\.0\\commons-io-2\.20\.0\.jar;', ''

Set-Content run.bat $content
Write-Host "run.bat rebuilt successfully"
