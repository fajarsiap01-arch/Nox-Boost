import subprocess, os

BLOAT_SERVICES_WIN = [
    "DiagTrack", "SysMain", "WSearch", "Spooler",
    "XblAuthManager", "XblGameSave", "XboxNetApiSvc",
    "Fax", "MapsBroker", "RetailDemo", "WMPNetworkSvc",
]

def disable_services():
    results = []
    if os.name == "nt":
        for s in BLOAT_SERVICES_WIN:
            r = subprocess.run(["sc", "stop", s], capture_output=True, text=True)
            results.append({"service": s, "stopped": r.returncode == 0})
    else:
        # Linux: systemctl stop opsional
        for s in ["bluetooth", "cups", "avahi-daemon"]:
            r = subprocess.run(["systemctl", "stop", s], capture_output=True, text=True)
            results.append({"service": s, "stopped": r.returncode == 0})
    return results

def restore_services():
    if os.name == "nt":
        for s in BLOAT_SERVICES_WIN:
            subprocess.run(["sc", "start", s], capture_output=True)
    return True
