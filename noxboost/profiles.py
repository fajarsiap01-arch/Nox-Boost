import yaml
from pathlib import Path

def load(cfg_path="config.yaml"):
    return yaml.safe_load(Path(cfg_path).read_text())

def game_by_name(cfg, name):
    for g in cfg.get("games", []):
        if g["name"].lower() == name.lower():
            return g
    return None

def game_by_process(cfg):
    import psutil
    running = {p.info["name"] for p in psutil.process_iter(["name"]) if p.info["name"]}
    for g in cfg.get("games", []):
        if g["exe"] in running:
            return g
    return None
