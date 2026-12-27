@echo off
setlocal
cd /d "%~dp0"

if not exist "db.properties" (
    copy /Y "db.properties.example" "db.properties" >nul
    echo File db.properties sudah dibuat dari contoh.
    echo Isi db.url, db.username, dan db.password setelah MySQL serta database Cloud Kos disiapkan.
    start "" notepad "db.properties"
    pause
    exit /b 1
)

call "%~dp0mvnw.cmd" -B "-Dcloudkos.buildDirectory=%TEMP%\cloud-kos-swing-build" package
if errorlevel 1 (
    echo Build gagal. Periksa pesan Maven di atas.
    pause
    exit /b 1
)

java -cp "%TEMP%\cloud-kos-swing-build\CloudKos.jar;%TEMP%\cloud-kos-swing-build\dist\mysql-connector-j-9.1.0.jar" id.cloudkos.ui.CloudKosSwingApplication
if errorlevel 1 (
    echo Aplikasi berhenti dengan error. Pastikan MySQL aktif dan db.properties benar.
    pause
    exit /b 1
)
