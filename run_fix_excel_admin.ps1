$originalCp = Get-Content run.cp -Raw
$parts = $originalCp -split ";"
$filteredParts = @()

foreach ($part in $parts) {
    # Skip ALL versions of problematic libraries from the original CP
    if ($part -match "poi-" -or $part -match "commons-io-" -or $part -match "commons-codec-" -or $part -match "commons-compress-") {
        # Skip
    } else {
        $filteredParts += $part
    }
}

$cp = $filteredParts -join ";"

# Explicitly add ONLY the latest versions found in the repository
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

# Add extra jars from run.ps1
$extraJars = @(
    "C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-api\2.23.1\log4j-api-2.23.1.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-core\2.23.1\log4j-core-2.23.1.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\client5\httpclient5\5.4.3\httpclient5-5.4.3.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\core5\httpcore5\5.3.4\httpcore5-5.3.4.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\core5\httpcore5-h2\5.3.4\httpcore5-h2-5.3.4.jar",
    "C:\Users\Logimax\.m2\repository\dev\failsafe\failsafe\3.3.2\failsafe-3.3.2.jar",
    "C:\Users\Logimax\.m2\repository\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar",
    "C:\Users\Logimax\.m2\repository\org\apache\xmlbeans\xmlbeans\5.2.1\xmlbeans-5.2.1.jar",
    "C:\Users\Logimax\.m2\repository\org\brotli\dec\0.1.2\dec-0.1.2.jar",
    "C:\Users\Logimax\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar"
)

foreach ($jar in ($latestJars + $extraJars)) {
    if ($cp -notlike "*$jar*") {
        $cp += ";$jar"
    }
}

$cp += ";target\classes"

# Run the program
java -cp $cp Winbull.trade.FixExcelAdmin
