$content = Get-Content run_main.bat -Raw
$content = $content.Trim()
$content = $content -replace '" Winbull.trade.Main', ';C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-api\2.23.1\log4j-api-2.23.1.jar;C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-core\2.23.1\log4j-core-2.23.1.jar" Winbull.trade.Main'
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.5\\commons-io-2\.5\.jar;', ''
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.6\\commons-io-2\.6\.jar;', ''
$content = $content -replace 'C:\\Users\\Logimax\\\.m2\\repository\\commons-io\\commons-io\\2\.11\.0\\commons-io-2\.11\.0\.jar;', ''
Set-Content run.bat $content
