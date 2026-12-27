import psutil, ctypes, os

def trim_working_set():
    """Windows: EmptyWorkingSet tiap proses. Linux: sync + drop cache."""
    freed = 0
    if os.name == "nt":
        for p in psutil.process_iter(["pid"]):
            try:
                handle = ctypes.windll.kernel32.OpenProcess(0x1F0FFF, False, p.info["pid"])
                if handle:
                    ctypes.windll.psapi.EmptyWorkingSet(handle)
                    ctypes.windll.kernel32.CloseHandle(handle)
            except Exception:
                continue
    else:
        try:
            with open("/proc/sys/vm/drop_caches", "w") as f:
                f.write("3")
        except PermissionError:
            return {"freed_mb": 0, "note": "butuh sudo untuk drop_caches"}
    m = psutil.virtual_memory()
    return {"total_mb": m.total // 1024 // 1024,
            "available_mb": m.available // 1024 // 1024,
            "percent": m.percent}
