Add-Type -Path "C:\Users\Logimax\.m2\repository\org\apache\poi\poi-ooxml\5.3.0\poi-ooxml-5.3.0.jar"

# Use .NET ZipArchive to read sheet names
Add-Type -AssemblyName System.IO.Compression.FileSystem

$zipPath = 'D:\work practise\Bullion1.xlsx'
$zip = [System.IO.Compression.ZipFile]::OpenRead($zipPath)

# Read workbook.xml to find sheet names
$entry = $zip.GetEntry('xl/workbook.xml')
$stream = $entry.Open()
$reader = New-Object System.IO.StreamReader($stream)
$xml = [xml]$reader.ReadToEnd()
$reader.Close()
$stream.Close()

Write-Host "=== All Sheet Names ==="
$ns = New-Object System.Xml.XmlNamespaceManager($xml.NameTable)
$ns.AddNamespace("s", "http://schemas.openxmlformats.org/spreadsheetml/2006/main")
$sheets = $xml.SelectNodes("//s:sheet", $ns)
foreach ($sheet in $sheets) {
    Write-Host "  - $($sheet.name)"
}

$zip.Dispose()
