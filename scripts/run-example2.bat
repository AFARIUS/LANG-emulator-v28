@echo off
cd /d "%~dp0.."
if not exist "examples\output" mkdir "examples\output"
call gradlew.bat run --args="examples/example2.txt examples/output/output2.yaml"