#!/usr/bin/env python3
"""Upload all 20 SmartInfrastructure 1.5.0 jars to a CurseForge project.

CurseForge has no API for project creation or icon upload (web UI only):
  1. Create the project at https://authors.curseforge.com/#/projects/create/choose-game
     (game: Minecraft, name: SmartInfrastructure, slug: smartinfrastructure).
  2. Upload publish/icons/curseforge-icon.png as the project icon in the web UI.
  3. Run: PROJECT_ID=<numeric id> python3 tools/publish_curseforge.py

Auth: CURSEFORGE_AUTHOR_TOKEN (X-Api-Token) against upload.curseforge.com.
"""
import json
import os
import subprocess
import sys

TOKEN = os.environ["CURSEFORGE_AUTHOR_TOKEN"]
PROJECT_ID = os.environ.get("PROJECT_ID", "")
if not PROJECT_ID:
    sys.exit("Set PROJECT_ID=<numeric CurseForge project id> first (web-UI creation required).")

CHANGELOG = (
    "SmartInfrastructure 1.5.0 — wireless redstone, node-based PLC editor, "
    "sensors, smart home, mining/combat drones, energy SCADA, 5-tier upgrades.\n\n"
    "Full documentation: https://github.com/MrLoLf/SmartInfrastructure/wiki"
)

# (loader, mc_version, jar_suffix, loader_display)
JOBS = []
for mc in ["1.21.1", "1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11",
           "26.1.2", "26.2", "26.3", "26.4.1"]:
    JOBS.append(("Fabric", mc, f"smartinfrastructure-1.5.0-fabric-minecraft-{mc}.jar"))
NEO_TAG = {"1.21.1": "1.21.1", "1.21.4": "21.4", "1.21.5": "21.5", "1.21.8": "21.8",
           "1.21.10": "21.10", "1.21.11": "21.11", "26.1.2": "26.1.2", "26.2": "26.2",
           "26.3": "26.3", "26.4.1": "26.4.1"}
for mc, tag in NEO_TAG.items():
    JOBS.append(("NeoForge", mc, f"smartinfrastructure-1.5.0-neoforge-minecraft-{tag}.jar"))

for loader, mc, fname in JOBS:
    jar = os.path.expanduser(f"~/builds/{fname}")
    if not os.path.exists(jar):
        print("MISSING", jar); continue
    meta = {
        "changelog": CHANGELOG,
        "changelogType": "text",
        "displayName": f"SmartInfrastructure 1.5.0 — Minecraft {mc} ({loader})",
        "gameVersionNames": [mc, loader, "Client", "Server"],
        "releaseType": "release",
        "isMarkedForManualRelease": False,
    }
    r = subprocess.run(
        ["curl", "-s", "-w", "\n%{http_code}", "-X", "POST",
         "-H", f"X-Api-Token: {TOKEN}",
         "--form-string", f"metadata={json.dumps(meta)}",
         "-F", f"file=@{jar}", f"https://upload.curseforge.com/api/projects/{PROJECT_ID}/upload-file"],
        capture_output=True, text=True)
    print(fname, "HTTP", r.stdout.rsplit("\n", 1)[-1], r.stdout[:120].replace("\n", " "))
