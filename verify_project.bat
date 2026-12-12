@echo off
setlocal
pushd "%~dp0"
call gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest
if errorlevel 1 goto failed
where py >nul 2>nul
if not errorlevel 1 (
    py -3 scripts\verify_project.py
    goto result
)
where python >nul 2>nul
if not errorlevel 1 (
    python scripts\verify_project.py
    goto result
)
if exist "C:\Program Files\WindowsApps\OpenAI.CodexPrimaryRuntime.v26-1210-742-0_26.1210.742.0_x64__3k8sg7r9htsxt\dependencies\python\python.exe" (
    "C:\Program Files\WindowsApps\OpenAI.CodexPrimaryRuntime.v26-1210-742-0_26.1210.742.0_x64__3k8sg7r9htsxt\dependencies\python\python.exe" scripts\verify_project.py
    goto result
)
echo Python 3 is required for automatic screenshots. The app can be run directly in Android Studio.
goto failed
:result
if errorlevel 1 goto failed
popd
exit /b 0
:failed
popd
exit /b 1
