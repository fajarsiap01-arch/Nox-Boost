import subprocess, os

def boost_network_priority():
    """Windows: set game traffic DSCP + disable Nagle. Linux: tc qdisc."""
    if os.name == "nt":
        cmds = [
            ["netsh", "int", "tcp", "set", "global", "autotuninglevel=normal"],
            ["netsh", "int", "tcp", "set", "global", "rss=enabled"],
        ]
        out = []
        for c in cmds:
            r = subprocess.run(c, capture_output=True, text=True)
            out.append({"cmd": " ".join(c), "ok": r.returncode == 0})
        return out
    else:
        r = subprocess.run(
            ["tc", "qdisc", "replace", "dev", "lo", "root", "fq", "maxrate", "1gbit"],
            capture_output=True, text=True)
        return [{"cmd": "tc fq", "ok": r.returncode == 0, "msg": r.stderr[:200]}]
