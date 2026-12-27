import psutil, os

def boost_game_process(exe_name: str):
    """Set priority game process ke HIGH, matiin child yang boros."""
    hits = []
    for p in psutil.process_iter(["pid", "name", "exe"]):
        try:
            if p.info["name"] and exe_name.lower() in p.info["name"].lower():
                if os.name == "nt":
                    p.nice(psutil.HIGH_PRIORITY_CLASS)
                else:
                    p.nice(-10)
                hits.append({"pid": p.info["pid"], "name": p.info["name"]})
        except (psutil.NoSuchProcess, psutil.AccessDenied):
            continue
    return hits

def set_priority_by_pid(pid: int, level: str = "high"):
    p = psutil.Process(pid)
    if os.name == "nt":
        mapping = {"normal": psutil.NORMAL_PRIORITY_CLASS,
                   "high": psutil.HIGH_PRIORITY_CLASS,
                   "realtime": psutil.REALTIME_PRIORITY_CLASS}
        p.nice(mapping.get(level, psutil.HIGH_PRIORITY_CLASS))
    else:
        p.nice({"normal": 0, "high": -10, "realtime": -20}.get(level, -10))
    return True
