#!/usr/bin/env python3
"""Uploads draconicntm-1.1.0.jar to an existing CurseForge project.

The project page itself must be created once in the CurseForge author console
(https://authors.curseforge.com) - the author API cannot create projects.

Usage:
    CURSEFORGE_TOKEN=<author API token> CURSEFORGE_PROJECT_ID=<numeric id> python3 tools/publish_curseforge.py

CURSEFORGE_PROJECT_ID is the numeric project id shown in the author console URL
(https://authors.curseforge.com/#/projects/<ID>/general) or in the project sidebar.

Token: https://authors.curseforge.com/#/settings/api-tokens
The script uses only the standard library.
"""
import json
import os
import secrets
import sys
import urllib.error
import urllib.request

API = "https://minecraft.curseforge.com/api"
HERE = os.path.dirname(os.path.abspath(__file__))
PUB = os.path.normpath(os.path.join(HERE, "..", "publishing"))
ROOT = os.path.normpath(os.path.join(HERE, "..", ".."))  # Addon repo root
USER_AGENT = "Twinky4evrolet/draconicntm/1.2.0 (github.com/Twinky4evrolet/draconicntm)"
VERSION_NUMBER = "1.2.0"
JAR_NAME = "draconicntm-%s.jar" % VERSION_NUMBER

# CurseForge gameVersion ids (https://minecraft.curseforge.com/api/game/versions)
GAME_VERSIONS = {
    "minecraft:1.21.1": 11779,
    "environment:Client": 9638,
    "environment:Server": 9639,
    "modloader:NeoForge": 10150,
    "java:Java 21": 11135,
}


def read_text(path):
    with open(path, "r", encoding="utf-8") as f:
        return f.read()


def find_jar():
    for p in (os.path.join(ROOT, "..", "dist", JAR_NAME),
              os.path.join(ROOT, "build", "libs", JAR_NAME)):
        if os.path.isfile(p):
            return os.path.normpath(p)
    raise SystemExit("%s not found (build it or copy to dist/)" % JAR_NAME)


def changelog_for_version():
    text = read_text(os.path.join(PUB, "CHANGELOG.md"))
    start = text.find("## " + VERSION_NUMBER)
    if start == -1:
        return text.strip()
    end = text.find("\n## ", start + 1)
    section = text[start:end if end != -1 else None]
    lines = [l.rstrip() for l in section.splitlines()]
    return "\n".join(lines).strip() + "\n"


def multipart(fields, files):
    boundary = "----draconicntm" + secrets.token_hex(16)
    parts = []
    for name, value in fields.items():
        parts.append(("--" + boundary + "\r\n"
                      "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n"
                      + value + "\r\n").encode("utf-8"))
    for name, filename, ctype, blob in files:
        parts.append(("--" + boundary + "\r\n"
                      "Content-Disposition: form-data; name=\"" + name + "\"; filename=\"" + filename + "\"\r\n"
                      "Content-Type: " + ctype + "\r\n\r\n").encode("utf-8"))
        parts.append(blob)
        parts.append(b"\r\n")
    parts.append(("--" + boundary + "--\r\n").encode("utf-8"))
    return b"".join(parts), "multipart/form-data; boundary=" + boundary


def main():
    token = os.environ.get("CURSEFORGE_TOKEN", "").strip()
    project_id = os.environ.get("CURSEFORGE_PROJECT_ID", "").strip()
    if not token:
        raise SystemExit("Set CURSEFORGE_TOKEN to a CurseForge author API token.")
    if not project_id.isdigit():
        raise SystemExit("Set CURSEFORGE_PROJECT_ID to the numeric CurseForge project id "
                         "(found in the author console URL).")

    metadata = {
        "changelog": changelog_for_version(),
        "changelogType": "markdown",
        "displayName": "Draconic NTM: Rad Shielding " + VERSION_NUMBER,
        "gameVersions": list(GAME_VERSIONS.values()),
        "releaseType": "release",
        "relations": {
            "projects": [
                {"slug": "draconic-evolution", "type": "requiredDependency"},
                {"slug": "ntm-decentralized-edition", "type": "requiredDependency"},
                {"slug": "curios", "type": "optionalDependency"},
            ]
        },
    }
    jar = find_jar()
    with open(jar, "rb") as f:
        jar_blob = f.read()
    payload, ctype = multipart(
        {"metadata": json.dumps(metadata, ensure_ascii=False)},
        [("file", os.path.basename(jar), "application/java-archive", jar_blob)],
    )

    url = "%s/projects/%s/upload-file" % (API, project_id)
    req = urllib.request.Request(url, data=payload, method="POST", headers={
        "X-Api-Token": token,
        "Content-Type": ctype,
        "User-Agent": USER_AGENT,
        "Accept": "application/json",
    })
    try:
        with urllib.request.urlopen(req, timeout=300) as resp:
            body = resp.read().decode("utf-8", "replace")
            print("uploaded:", body)
    except urllib.error.HTTPError as e:
        detail = e.read().decode("utf-8", "replace")
        raise SystemExit("CurseForge API error %s: %s" % (e.code, detail))


if __name__ == "__main__":
    main()
