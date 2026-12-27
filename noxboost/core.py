import asyncio
from . import profiles, guard
from .modules import process, memory, cpu, service, network, visual, cleanup

class Boost:
    def __init__(self, cfg_path="config.yaml"):
        self.cfg = profiles.load(cfg_path)
        self.guard = guard.StateGuard(self.cfg.get("backup_file", "noxboost_state.json"))

    async def run(self, game_name: str | None = None):
        log = []
        g = None
        if game_name:
            g = profiles.game_by_name(self.cfg, game_name)
        else:
            g = profiles.game_by_process(self.cfg)
        if g:
            log.append(f"🎮 target: {g['name']} ({g['exe']})")
            hits = process.boost_game_process(g["exe"])
            log.append(f"   process boosted: {hits or 'belum running'}")
        else:
            log.append("🎮 tidak ada game terdeteksi — boost global")

        log.append("🧠 trim memory ...")
        log.append(str(memory.trim_working_set()))

        log.append("⚡ cpu performance ...")
        log.append(str(cpu.set_cpu_performance()))

        log.append("🔧 disable bloat services ...")
        log.append(str(service.disable_services()))

        log.append("🌐 network priority ...")
        log.append(str(network.boost_network_priority()))

        log.append("🖼  visual trim ...")
        log.append(str(visual.trim_visuals()))

        log.append("🧹 temp cleanup ...")
        log.append(str(cleanup.clean_temp()))

        self.guard.snapshot("last_boost", log)
        return log

    async def restore(self):
        cpu.restore_cpu_balanced()
        service.restore_services()
        return "restored to default"
