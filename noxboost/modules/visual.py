import subprocess, os

def trim_visuals():
    """Matiin animasi + transparency, kurangi overhead GPU/CPU."""
    if os.name == "nt":
        cmds = [
            ["reg", "add", r"HKCU\Software\Microsoft\Windows\CurrentVersion\Explorer\VisualEffects",
             "/v", "VisualFXSetting", "/t", "REG_DWORD", "/d", "2", "/f"],
            ["reg", "add", r"HKCU\Control Panel\Desktop",
             "/v", "UserPreferencesMask", "/t", "REG_BINARY",
             "/d", "9012038010000000", "/f"],
            ["reg", "add", r"HKCU\Software\Microsoft\Windows\CurrentVersion\Themes\Personalize",
             "/v", "EnableTransparency", "/t", "REG_DWORD", "/d", "0", "/f"],
        ]
        out = []
        for c in cmds:
            r = subprocess.run(c, capture_output=True, text=True)
            out.append({"cmd": c[-4], "ok": r.returncode == 0})
        return out
    return [{"note": "visual trim hanya untuk Windows"}]
