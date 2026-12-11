@echo off
cd /d "%~dp0.."
if not exist "examples\output" mkdir "examples\output"
call gradlew.bat run --args="examples/example3.txt examples/output/output3.yaml"