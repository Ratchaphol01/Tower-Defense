"""Build the Thai PDF from Project_Report.md on macOS with Core Text and Graphviz."""
from pathlib import Path
import json
import os
import shutil
import re
import subprocess
import sys
import tempfile

support = Path(__file__).resolve().parent
docs = support.parent

def diagram_cache(work):
    cache = work / "diagrams"
    subprocess.run([sys.executable, support / "diagrams.py", cache], check=True)
    return cache

def read_blocks(content, cache):
    lines = iter(content.splitlines())
    blocks = []
    highlights = []
    for line in lines:
        line = line.strip()
        if not line:
            continue
        if line.startswith("<!-- highlight:"):
            highlights = [int(n) for n in re.findall(r"\d+", line)]
        elif line == "<!-- pair -->":
            blocks.append({"kind": "pair"})
        elif line.startswith("<!--"):
            continue
        elif line.startswith("#"):
            match = re.match(r"(#+) (.*)", line)
            blocks.append({"kind": "heading", "level": len(match[1]), "text": match[2]})
        elif line.startswith("!["):
            match = re.fullmatch(r"!\[(.*)\]\((.*)\)", line)
            path = (docs / match[2]).resolve(strict=True)
            if path.suffix.lower() == ".svg":
                path = (cache / (path.stem + ".pdf")).resolve(strict=True)
            blocks.append({"kind": "figure", "text": match[1], "path": str(path)})
        elif line.startswith("|"):
            row = [cell.strip() for cell in line.strip("|").split("|")]
            if all(re.fullmatch(r"[:\-]+", cell) for cell in row):
                continue
            if blocks and blocks[-1]["kind"] == "table":
                blocks[-1]["rows"].append(row)
            else:
                blocks.append({"kind": "table", "rows": [row]})
        elif line.startswith("```"):
            code = []
            for text in lines:
                if text.startswith("```"):
                    break
                code.append(text)
            blocks.append({"kind": "code", "text": "\n".join(code), "highlights": highlights,
                           "language": line[3:]})
            highlights = []
        elif line.startswith("*") and not line.startswith("**") and line.endswith("*"):
            blocks.append({"kind": "caption", "text": line[1:-1]})
        else:
            blocks.append({"kind": "body", "text": line})
    return blocks

with tempfile.TemporaryDirectory(prefix="tower-report-render-") as directory:
    work = Path(directory)
    cache = diagram_cache(work)
    content = (docs / "Project_Report.md").read_text()
    pages = [
        {"landscape": "<!-- landscape -->" in page, "blocks": read_blocks(page, cache)}
        for page in content.split("<!-- page -->")
    ]
    specification = work / "specification.json"
    specification.write_text(json.dumps(pages, ensure_ascii=False))
    cache_path = os.environ.get("TOWER_REPORT_SWIFT_CACHE", work / "swift-cache")
    candidate = work / "Project_Report.pdf"
    subprocess.run(["swift", "-module-cache-path", cache_path,
                    support / "RenderReport.swift", specification, candidate], check=True)
    shutil.copy2(candidate, docs / "Project_Report.pdf")
