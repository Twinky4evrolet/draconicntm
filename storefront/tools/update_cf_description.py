#!/usr/bin/env python3
"""Updates the CurseForge project description via the author API.

Usage:
    CURSEFORGE_TOKEN=<author token> CURSEFORGE_PROJECT_ID=1918951 \
        python3 tools/update_cf_description.py [metadata.json]

Default payload: publishing/curseforge/description.html as the "description" field.
The endpoint expects a multipart form with a "metadata" JSON field (same style as upload-file).
"""
import json
import os
import secrets
import sys
import urllib.error
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
PUB = os.path.normpath(os.path.join(HERE, "..", "publishing"))
API = "https://minecraft.curseforge.com/api"


def multipart(fields):
    boundary = "----draconicntm" + secrets.token_hex(16)
    parts = []
    for name, value in fields.items():
        parts.append(("--" + boundary + "\r\n"
                      "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n"
                      + value + "\r\n").encode("utf-8"))
    parts.append(("--" + boundary + "--\r\n").encode("utf-8"))
    return b"".join(parts), "multipart/form-data; boundary=" + boundary


def main():
    token = os.environ.get("CURSEFORGE_TOKEN", "").strip()
    project_id = os.environ.get("CURSEFORGE_PROJECT_ID", "").strip()
    if not token or not project_id.isdigit():
        raise SystemExit("Set CURSEFORGE_TOKEN and CURSEFORGE_PROJECT_ID")

    html = open(os.path.join(PUB, "curseforge", "description.html"), encoding="utf-8").read()
    metadata = {"description": html}
    if len(sys.argv) > 1:
        extra = json.load(open(sys.argv[1], encoding="utf-8"))
        metadata.update(extra)

    payload, ctype = multipart({"metadata": json.dumps(metadata, ensure_ascii=False)})
    url = "%s/projects/%s/update-project" % (API, project_id)
    req = urllib.request.Request(url, data=payload, method="POST", headers={
        "X-Api-Token": token,
        "Content-Type": ctype,
        "User-Agent": "Twinky4evrolet/draconicntm/1.2.0",
        "Accept": "application/json",
    })
    try:
        with urllib.request.urlopen(req, timeout=120) as resp:
            print("status:", resp.status, resp.read().decode("utf-8", "replace"))
    except urllib.error.HTTPError as e:
        print("error", e.code, e.read().decode("utf-8", "replace"))


if __name__ == "__main__":
    main()
