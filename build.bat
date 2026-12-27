@echo off
if not exist .venv python -m venv .venv
call .venv\Scripts\activate
pip install -q -r requirements.txt pyinstaller
pyinstaller --onefile --name noxboost --add-data "config.yaml;." noxboost\__main__.py
echo binary: dist\noxboost.exe
