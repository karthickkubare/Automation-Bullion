$cp = Get-Content run.cp -Raw
$cp = $cp.Trim()
javac -cp $cp src/main/java/Winbull/trade/*.java -d target/classes
