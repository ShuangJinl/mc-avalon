from PIL import Image, ImageDraw
from pathlib import Path

OUT = Path(r"e:\game\mc\mods\avalon\src\main\resources\assets\avalon\textures\item")
MODELS = Path(r"e:\game\mc\mods\avalon\src\main\resources\assets\avalon\models\item")
OUT.mkdir(parents=True, exist_ok=True)
MODELS.mkdir(parents=True, exist_ok=True)


def card(bg, accent, mark=None):
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([1, 1, 30, 30], radius=4, fill=bg, outline=accent, width=2)
    d.rectangle([5, 5, 26, 10], fill=accent)
    if mark == "eye":
        d.ellipse([10, 14, 22, 24], outline=accent, width=2)
        d.ellipse([14, 17, 18, 21], fill=accent)
    elif mark == "shield":
        d.polygon([(16, 12), (24, 16), (22, 26), (16, 28), (10, 26), (8, 16)], outline=accent)
        d.line([(16, 14), (16, 26)], fill=accent, width=2)
    elif mark == "crown":
        d.polygon([(8, 22), (8, 14), (12, 18), (16, 12), (20, 18), (24, 14), (24, 22)], fill=accent)
    elif mark == "mask":
        d.ellipse([8, 14, 24, 26], fill=accent)
        d.ellipse([11, 17, 15, 21], fill=bg)
        d.ellipse([17, 17, 21, 21], fill=bg)
    elif mark == "dagger":
        d.polygon([(16, 10), (18, 20), (16, 28), (14, 20)], fill=accent)
        d.line([(12, 14), (20, 14)], fill=accent, width=2)
    elif mark == "claw":
        for x in (11, 16, 21):
            d.line([(x, 14), (x, 26)], fill=accent, width=2)
    elif mark == "check":
        d.line([(8, 18), (14, 24), (24, 12)], fill=accent, width=3)
    elif mark == "x":
        d.line([(10, 12), (22, 24)], fill=accent, width=3)
        d.line([(22, 12), (10, 24)], fill=accent, width=3)
    elif mark == "star":
        d.polygon(
            [(16, 10), (18, 15), (24, 15), (19, 19), (21, 25), (16, 21), (11, 25), (13, 19), (8, 15), (14, 15)],
            fill=accent,
        )
    elif mark == "book":
        d.rectangle([9, 12, 23, 26], outline=accent, width=2)
        d.line([(16, 12), (16, 26)], fill=accent, width=1)
    elif mark == "mic":
        d.ellipse([12, 10, 20, 20], outline=accent, width=2)
        d.line([(16, 20), (16, 26)], fill=accent, width=2)
        d.line([(12, 26), (20, 26)], fill=accent, width=2)
    elif mark == "vote_y":
        d.ellipse([8, 10, 24, 26], outline=accent, width=2)
        d.line([(12, 18), (15, 22), (21, 14)], fill=accent, width=2)
    elif mark == "vote_n":
        d.ellipse([8, 10, 24, 26], outline=accent, width=2)
        d.line([(12, 14), (20, 22)], fill=accent, width=2)
        d.line([(20, 14), (12, 22)], fill=accent, width=2)
    elif mark == "blade":
        d.polygon([(22, 8), (24, 10), (14, 26), (10, 24), (12, 20)], fill=accent)
        d.rectangle([8, 22, 14, 28], fill=(80, 60, 40, 255))
    return img


items = {
    "role_merlin": ((20, 60, 90, 255), (80, 220, 255, 255), "eye"),
    "role_percival": ((20, 40, 110, 255), (90, 140, 255, 255), "shield"),
    "role_servant": ((25, 70, 35, 255), (120, 220, 120, 255), "crown"),
    "role_morgana": ((70, 30, 90, 255), (230, 140, 255, 255), "mask"),
    "role_assassin": ((90, 20, 25, 255), (255, 80, 80, 255), "dagger"),
    "role_minion": ((70, 15, 20, 255), (180, 40, 40, 255), "claw"),
    "role_mordred": ((45, 15, 70, 255), (160, 80, 220, 255), "mask"),
    "ready_token": ((20, 80, 40, 255), (100, 255, 140, 255), "check"),
    "evil_done": ((70, 15, 20, 255), (255, 90, 90, 255), "x"),
    "reveal_done": ((20, 70, 90, 255), (120, 230, 255, 255), "book"),
    "speech_done": ((90, 60, 15, 255), (255, 200, 60, 255), "mic"),
    "leader_badge": ((90, 70, 10, 255), (255, 215, 60, 255), "star"),
    "vote_approve": ((20, 80, 35, 255), (100, 240, 120, 255), "vote_y"),
    "vote_reject": ((90, 25, 25, 255), (255, 100, 100, 255), "vote_n"),
    "quest_success": ((15, 70, 90, 255), (80, 220, 255, 255), "check"),
    "quest_fail": ((80, 20, 25, 255), (220, 60, 60, 255), "x"),
    "assassin_blade": ((50, 15, 20, 255), (220, 220, 230, 255), "blade"),
    "identity_card": ((40, 40, 55, 255), (200, 180, 100, 255), "crown"),
}

for name, (bg, accent, mark) in items.items():
    card(bg, accent, mark).save(OUT / f"{name}.png")
    (MODELS / f"{name}.json").write_text(
        '{\n  "parent": "minecraft:item/generated",\n  "textures": { "layer0": "avalon:item/%s" }\n}\n'
        % name,
        encoding="utf-8",
    )

print("wrote", len(items), "textures+models")
