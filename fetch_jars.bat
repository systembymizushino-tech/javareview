@echo off
cd /d "%~dp0"
where py >nul 2>nul && (set "PY=py -3") || (set "PY=python")
%PY% -u tools\fetch_jars.py > fetch_log.txt 2>&1
type fetch_log.txt
pause
