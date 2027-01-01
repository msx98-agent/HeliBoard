#!/usr/bin/env python3
"""Generate the bundled index from the repository's Unicode emoji-test data."""
from pathlib import Path
import re

root = Path(__file__).resolve().parents[2]
data = root / "tools/make-emoji-keys/src/main/resources/emoji/ucd/17.0/emoji-test.txt"
assets = root / "app/src/main/assets/emoji"
names = {}
for line in data.read_text(encoding="utf-8").splitlines():
    match = re.match(r"^([0-9A-F ]+);\s*fully-qualified\s*#\s*\S+\s+E[\d.]+\s+(.+)$", line)
    if match:
        emoji = "".join(chr(int(cp, 16)) for cp in match[1].split())
        names[emoji] = match[2]
# Use the same base emoji as the picker, leaving tone variants to its popups.
base = set()
for path in sorted(assets.glob("*.txt")):
    if path.name in ("minApi.txt", "EMOTICONS.txt"):
        continue
    base.update(line.split()[0] for line in path.read_text(encoding="utf-8").splitlines() if line.strip())
with (assets / "search.tsv").open("w", encoding="utf-8") as out:
    out.write("# © 2025 Unicode®, Inc. Terms: https://www.unicode.org/terms_of_use.html\n")
    out.write("# Unicode Emoji 17.0 names; see tools/make-emoji-keys/src/main/resources/emoji/ucd/17.0/emoji-test.txt\n")
    for emoji, name in names.items():
        if emoji in base:
            out.write(f"{emoji}\t{name}\n")
