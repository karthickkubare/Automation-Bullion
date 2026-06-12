$cp = (Get-Content "d:\work practise\trade\run_deduped.cp" -Raw).Trim()
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\client5\httpclient5\5.4.3\httpclient5-5.4.3.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\core5\httpcore5\5.3.4\httpcore5-5.3.4.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\core5\httpcore5-h2\5.3.4\httpcore5-h2-5.3.4.jar"
$cp += ";C:\Users\Logimax\.m2\repository\dev\failsafe\failsafe\3.3.2\failsafe-3.3.2.jar"
$cp += ";C:\Users\Logimax\.m2\repository\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\xmlbeans\xmlbeans\5.2.1\xmlbeans-5.2.1.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\brotli\dec\0.1.2\dec-0.1.2.jar"
$cp += ";C:\Users\Logimax\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-api\2.23.1\log4j-api-2.23.1.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-core\2.23.1\log4j-core-2.23.1.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\commons\commons-collections4\4.4\commons-collections4-4.4.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\poi\poi-ooxml-lite\5.3.0\poi-ooxml-lite-5.3.0.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\commons\commons-compress\1.28.0\commons-compress-1.28.0.jar"
$cp += ";C:\Users\Logimax\.m2\repository\org\apache\commons\commons-lang3\3.19.0\commons-lang3-3.19.0.jar"
$cp += ";target\classes;src\main\resources"

java -cp $cp Winbull.trade.Main
