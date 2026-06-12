$content = Get-Content run_main.bat -Raw
$content = $content.Trim()
$content = $content -replace '" Winbull.trade.Main', ';C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-api\2.23.1\log4j-api-2.23.1.jar;C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-core\2.23.1\log4j-core-2.23.1.jar;C:\Users\Logimax\.m2\repository\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar" Winbull.trade.Main'
Set-Content run.bat $content
