@echo off
cd /d "%~dp0.."
if not exist "examples\output" mkdir "examples\output"
call gradlew.bat run --args="examples/example1.txt examples/output/output1.yaml"