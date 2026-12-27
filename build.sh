#!/usr/bin/env bash
set -e
source .venv/bin/activate 2>/dev/null || python3 -m venv .venv && source .venv/bin/activate
pip install -q -r requirements.txt pyinstaller
pyinstaller --onefile --name noxboost \
  --add-data "config.yaml:." \
  --collect-submodules noxboost \
  -m noxboost.ui 2>/dev/null || \
pyinstaller --onefile --name noxboost \
  --add-data "config.yaml:." \
  noxboost/__main__.py
echo "binary: dist/noxboost"
