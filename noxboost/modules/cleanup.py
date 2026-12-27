import os, shutil, tempfile
from pathlib import Path

def clean_temp():
    freed = 0
    paths = [tempfile.gettempdir()]
    if os.name == "nt":
        paths += [r"C:\Windows\Temp", os.path.expanduser(r"~\AppData\Local\Temp")]
    else:
        paths += ["/tmp", "/var/tmp"]
    for p in set(paths):
        if not os.path.isdir(p):
            continue
        for root, dirs, files in os.walk(p):
            for f in files:
                try:
                    fp = os.path.join(root, f)
                    freed += os.path.getsize(fp)
                    os.remove(fp)
                except Exception:
                    continue
    return {"freed_mb": round(freed / 1024 / 1024, 2)}
