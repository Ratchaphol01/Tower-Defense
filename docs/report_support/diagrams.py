"""Render source-checked report diagrams as SVG and print-ready vector PDF."""
import argparse
from pathlib import Path
import subprocess

parser = argparse.ArgumentParser()
parser.add_argument("cache", type=Path)
args = parser.parse_args()
docs = Path(__file__).resolve().parents[1]
args.cache.mkdir(parents=True, exist_ok=True)
output = docs / "report_support" / "diagrams"
output.mkdir(exist_ok=True)

theme = """
graph [bgcolor="transparent", pad=".10", nodesep=".22", ranksep=".40", fontname="Helvetica", fontsize=12];
node [shape=box, style="rounded,filled", color="#abc1c2", fillcolor="#f1f7f6", fontname="Helvetica", fontsize=13, margin=".12,.07"];
edge [color="#476c74", fontcolor="#314d59", fontname="Helvetica", fontsize=10, arrowsize=.7];
"""

diagrams = {
"architecture": r"""
rankdir=TB;
subgraph cluster_launcher { label="Launcher JVM"; color="#abc1c2"; L [label="Launcher\nextract modules / wait for child"]; }
subgraph cluster_game { label="Game JVM"; color="#abc1c2";
 A [label="Main\nStage + Scene + shared SoundManager"];
 M [label="MainMenu"];
 C [label="GameController\nAnimationTimer + session state"];
 V [label="GameScreen\nbattlefield, HUD, input + effects"];
 S [label="GameMap / WaveManager\nHero / Enemy / Projectile"];
 R [label="AssetLoader / SoundManager"];
 {rank=same; M C}
 {rank=same; V S R}
 A -> M [label="menu root"]; A -> C [label="new session"];
 C -> V [label="updates"]; V -> C [label="actions"];
 C -> S [label="simulation"]; A -> R [label="audio"];
 V -> R [label="assets"]; M -> R;
}
L -> A [label="ProcessBuilder starts separate JVM"];
""",
"packages": r"""
rankdir=LR;
node [shape=box]; edge [style=dashed,arrowhead=vee];
application -> controller; application -> ui; application -> utils;
controller -> enemy; controller -> logic; controller -> tower; controller -> ui; controller -> utils;
ui -> controller; ui -> enemy; ui -> logic; ui -> tower; ui -> utils;
tower -> enemy; enemy -> interfaces; enemy -> logic; logic -> enemy;
""",
"placement-flow": r"""
rankdir=TB;
{rank=same; A B C}
{rank=same; D E F}
A [label="Shop hero + pad"]; B [shape=diamond,label="Session, pad,\ngold, new hero OK?"]; C [label="Reject purchase"]; D [label="Reserve pad"]; E [label="Set center + add hero"]; F [label="Update gold + view"];
A -> B; B -> C [label="no"]; B -> D [label="yes"]; D -> E -> F;
""",
"wave-flow": r"""
rankdir=TB;
{rank=same; A B C D}
{rank=same; H G F E}
A [label="Start next wave"]; B [label="Queue robots\nfirst eligible update spawns"]; C [shape=diamond,label="Base HP = 0?"]; D [label="Defeat"]; E [shape=diamond,label="Queue + map\nempty?"]; F [shape=diamond,label="Final wave?"]; G [label="Victory"]; H [label="Ready"]; I [label="Continue next frame"];
A -> B -> C; C -> D [label="yes"]; C -> E [label="no"]; E -> I [label="no"]; E -> F [label="yes"]; F -> G [label="yes"]; F -> H [label="no"];
""",
"game-loop": r"""
rankdir=TB;
A [label="JavaFX pulse: handle(now)"]; B [label="Compute seconds; first frame = 0"]; C [label="Move active enemies; spawn at most one"]; D [label="Advance old impacts and shots"]; E [label="Advance sprites; run release cues"]; F [label="Cooldowns, targets, immediate damage"]; G [label="Remove dead or arrivals; update gold and HP"]; H [label="Sync views; evaluate outcome"];
A -> B -> C -> D -> E -> F -> G -> H;
""",
"combat-flow": r"""
rankdir=TB;
{rank=same; A B C}
{rank=same; D E F G}
A [label="Reduce cooldown"]; B [shape=diamond,label="Ready + eligible\ntarget?"]; C [label="Skip hero this frame"]; D [label="Apply damage now"]; E [label="Reset cooldown"]; F [label="Animate / release"]; G [label="Impact sound + FX"];
A -> B; B -> C [label="no"]; B -> D [label="yes"]; D -> E -> F -> G;
""",
}

for name, body in diagrams.items():
    source = "digraph G {\n" + theme + body + "\n}"
    for extension, path in (("svg", output / f"{name}.svg"), ("pdf", args.cache / f"{name}.pdf")):
        subprocess.run(["dot", f"-T{extension}", "-o", path], input=source.encode(), check=True)
