@echo off
echo Starting Google OAuth Setup...
powershell -ExecutionPolicy Bypass -File "%~dp0setup-google-oauth.ps1"
pause

