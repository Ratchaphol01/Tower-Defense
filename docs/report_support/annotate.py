"""Add numbered callouts to actual 1280×720 JavaFX scene snapshots."""
from pathlib import Path
import sys
from PIL import Image, ImageDraw, ImageFont

positions = {
    "menu": [(791, 356), (791, 439), (791, 522), (791, 605)],
    "instructions": [(352, 242), (940, 153)],
    "settings": [(458, 322), (458, 403), (880, 171)],
    "battlefield": [(93, 69), (392, 69), (650, 69), (827, 72), (1103, 130), (1200, 664), (247, 270)],
    "placement-valid": [(125, 318), (207, 362), (1124, 147)],
    "placement-invalid": [(122, 314), (1110, 364)],
    "inspection": [(130, 321), (1034, 381), (1207, 474)],
    "combat": [(28, 201), (150, 255), (1226, 670)],
    "pause": [(769, 307), (769, 370), (769, 432), (769, 493)],
    "pause-settings": [(456, 332), (456, 415), (757, 485)],
    "victory": [(806, 366), (429, 458), (849, 458)],
    "defeat": [(791, 357), (428, 445), (849, 445)],
}
capture_dir = Path(sys.argv[1])
output_dir = Path(__file__).resolve().parent / "screenshots"
font = ImageFont.truetype("/System/Library/Fonts/Supplemental/Arial Bold.ttf", 21)
for name, markers in positions.items():
    original = capture_dir / (name + ".png")
    with Image.open(original) as source:
        assert source.size == (1280, 720)
        shot = source.convert("RGB")
    draw = ImageDraw.Draw(shot)
    for idx, (x, y) in enumerate(markers, 1):
        draw.ellipse((x-16, y-16, x+16, y+16), fill="#ffffff", outline="#163d43", width=3)
        draw.text((x, y), str(idx), font=font, fill="#14282c", anchor="mm", stroke_width=0)
    shot.save(output_dir / (name + ".jpg"), quality=94, subsampling=0, optimize=True)
