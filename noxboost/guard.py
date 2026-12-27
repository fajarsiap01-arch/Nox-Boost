import json
from pathlib import Path

class StateGuard:
    def __init__(self, path="noxboost_state.json"):
        self.path = Path(path)
        self.data = json.loads(self.path.read_text()) if self.path.exists() else {}

    def snapshot(self, key, value):
        self.data[key] = value
        self.path.write_text(json.dumps(self.data, indent=2))

    def get(self, key, default=None):
        return self.data.get(key, default)
