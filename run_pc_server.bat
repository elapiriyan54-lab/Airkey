@echo off
title AirKey 5 GHz Wi-Fi Receiver (120Hz UDP Fast-Lane + Win32 SendInput)
echo ============================================================
echo   AirKey Windows Companion Server Launcher
echo ============================================================
echo.

where python >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Python is not installed or not in PATH.
    echo Download Python 3 from https://www.python.org/downloads/
    pause
    exit /b 1
)

echo Checking required package (websockets)...
python -c "import websockets" >nul 2>nul
if %errorlevel% neq 0 (
    echo Installing websockets...
    python -m pip install --upgrade websockets
)

echo.
echo Starting AirKey Receiver (WS :8765, Discovery :8766, UDP Fast-Lane :8767)...
echo Native Win32 user32.SendInput is active (zero pyautogui mouse overhead).
echo If Windows Defender Firewall prompts, allow Private and Public access.
echo.
python "%~dp0pc_receiver.py"
set "AIRKEY_EXIT=%errorlevel%"
if "%AIRKEY_EXIT%"=="42" (
    exit 0
)
if not "%AIRKEY_EXIT%"=="0" (
    echo.
    echo [ERROR] AirKey Receiver exited with code %AIRKEY_EXIT%.
    pause
)
exit /b %AIRKEY_EXIT%
