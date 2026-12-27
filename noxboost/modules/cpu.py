import subprocess, os

def set_cpu_performance():
    if os.name == "nt":
        # powercfg high performance
        r = subprocess.run(
            ["powercfg", "/setactive", "8c5e7fda-e8bf-4a96-9a85-a6e23a8c635c"],
            capture_output=True, text=True)
        return {"ok": r.returncode == 0, "msg": r.stderr or "high performance set"}
    else:
        try:
            for gov in ["/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor"]:
                with open(gov, "w") as f:
                    f.write("performance")
            return {"ok": True, "msg": "governor -> performance"}
        except Exception as e:
            return {"ok": False, "msg": str(e)}

def restore_cpu_balanced():
    if os.name == "nt":
        subprocess.run(
            ["powercfg", "/setactive", "381b4222-f694-41f0-9685-ff5bb260df2e"],
            capture_output=True)
    return True
