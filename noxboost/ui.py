from textual.app import App, ComposeResult
from textual.containers import Horizontal, Vertical
from textual.widgets import Header, Footer, Input, RichLog, Static, Button
from textual.binding import Binding
from .core import Boost

CSS = """
Screen { background: #0a0a0c; color: #e5e7eb; }
Header { background: #121216; color: #ff0033; }
Footer { background: #121216; color: #6b7280; }
#main { layout: horizontal; height: 1fr; }
#sidebar { width: 30; background: #121216; border-right: solid #ff0033; padding: 1 2; }
#chat { width: 1fr; padding: 1 2; background: #0a0a0c; }
#log { border: none; background: #0a0a0c; }
#brand { color: #ff0033; text-style: bold; }
#sub { color: #00e5ff; }
Input { background: #121216; border: tall #ff0033; color: #e5e7eb; }
Input:focus { border: tall #00e5ff; }
Button { background: #121216; color: #ff0033; border: solid #ff0033; }
Button:hover { background: #ff0033; color: #0a0a0c; }
"""

class NoxBoostUI(App):
    CSS = CSS
    BINDINGS = [Binding("ctrl+c", "quit", "quit")]
    def __init__(self):
        super().__init__()
        self.boost = Boost()

    def compose(self) -> ComposeResult:
        yield Header(show_clock=True)
        with Horizontal(id="main"):
            with Vertical(id="sidebar"):
                yield Static("N O X", id="brand")
                yield Static("BOOST", id="sub")
                yield Static("")
                yield Static("· process priority")
                yield Static("· memory trim")
                yield Static("· cpu performance")
                yield Static("· service disable")
                yield Static("· network qos")
                yield Static("· visual trim")
                yield Static("· temp cleanup")
            with Vertical(id="chat"):
                yield RichLog(id="log", markup=True, wrap=True)
        yield Input(placeholder="nama game (atau kosong utk auto)...", id="prompt")
        yield Footer()

    async def on_input_submitted(self, ev: Input.Submitted):
        game = ev.value.strip() or None
        log = self.query_one("#log", RichLog)
        log.write(f"[bold #00e5ff]boost ›[/] {game or 'auto-detect'}")
        self.query_one("#prompt", Input).value = ""
        log.write("[#6b7280]running boost sequence...[/]")
        try:
            results = await self.boost.run(game)
            for line in results:
                log.write(f"[#ff0033]›[/] {line}")
        except Exception as e:
            log.write(f"[#ff0033]error:[/] {e}")

if __name__ == "__main__":
    NoxBoostUI().run()
