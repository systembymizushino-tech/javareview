@echo off
cd /d "%~dp0"
set PYTHONIOENCODING=utf-8
where py >nul 2>nul && (set "PY=py -3") || (set "PY=python")
echo Asking Gemini to solve the 10 Java problems (round 2, 3 attempts each)...
%PY% -u tools\generate.py --attempts 3 --tag r2 > generate_log.txt 2>&1
type generate_log.txt
pause
