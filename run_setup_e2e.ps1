$originalCp = Get-Content run.cp -Raw
$parts = $originalCp -split ";"
$filteredParts = @()

foreach ($part in $parts) {
    if ($part -match "poi-" -or $part -match "commons-io-" -or $part -match "commons-codec-" -or $part -match "commons-compress-") {
    } else {
        $filteredParts += $part
    }
}

$cp = $filteredParts -join ";"

$latestJars = @(
    "C:\Users\Logimax\.m2\repository\org\apache\poi\poi\5.4.1\poi-5.4.1.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\poi\poi-ooxml\5.3.0\poi-ooxml-5.3.0.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\poi\poi-ooxml-lite\5.3.0\poi-ooxml-lite-5.3.0.jar",
    "C:\Users\Logimax\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar",
    "C:\Users\Logimax\.m2\repository\commons-codec\commons-codec\1.19.0\commons-codec-1.19.0.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\commons\commons-compress\1.28.0\commons-compress-1.28.0.jar",
    "C:\Users\Logimax\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\commons\commons-lang3\3.19.0\commons-lang3-3.19.0.jar"
)

$extraJars = @(
    "C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-api\2.23.1\log4j-api-2.23.1.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-core\2.23.1\log4j-core-2.23.1.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\xmlbeans\xmlbeans\5.2.1\xmlbeans-5.2.1.jar"
)

foreach ($jar in ($latestJars + $extraJars)) {
    if ($cp -notlike "*$jar*") {
        $cp += ";$jar"
    }
}

$cp += ";."

java -cp $cp SetupEndToEnd
