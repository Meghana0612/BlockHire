Set WshShell = CreateObject("WScript.Shell")

' ==============================
' BlockHire One-Click Launcher
' ==============================

' Java 21
WshShell.Environment("PROCESS")("JAVA_HOME") = "C:\Program Files\Eclipse Adoptium\jdk-21.0.7.6-hotspot"

' Start IPFS silently
WshShell.Run "cmd /c cd /d C:\Users\megha\Apps\kubo_v0.43.0\kubo && ipfs.exe daemon", 0, False

' Wait for IPFS
WScript.Sleep 5000

' Start Spring Boot backend silently
WshShell.Run "cmd /c cd /d C:\Users\megha\Downloads\BlockhireBackend\blockhire-backend && java -jar target\blockhire-backend-1.0.0.jar", 0, False

' Wait for Spring Boot
WScript.Sleep 15000

' Start BlockHire desktop application
WshShell.Run "C:\Users\megha\Downloads\BlockhireBackend\BlockHireLauncher\package\output\BlockHire\BlockHire.exe", 1, False