#!/usr/bin/env python3
"""Creates/updates a GitHub release and uploads the addon jar.

Usage:
    GH_TOKEN=<token> python3 tools/publish_github_release.py

Reads the changelog section for VERSION_NUMBER from publishing/CHANGELOG.md and
uploads dist/draconicntm-<version>.jar (or addon/build/libs) to the release tagged
v<version>. Re-running replaces the existing asset of the same name.
"""
import json
import os
import urllib.error
import urllib.request

REPO = "Twinky4evrolet/draconicntm"
VERSION_NUMBER = "1.2.0"
TAG = "v" + VERSION_NUMBER
JAR_NAME = "draconicntm-%s.jar" % VERSION_NUMBER
API = "https://api.github.com"
UPLOADS = "https://uploads.github.com"

HERE = os.path.dirname(os.path.abspath(__file__))
PUB = os.path.normpath(os.path.join(HERE, "..", "publishing"))
ROOT = os.path.normpath(os.path.join(HERE, "..", ".."))  # Addon repo root


def read_text(path):
    with open(path, "r", encoding="utf-8") as f:
        return f.read()


def find_jar():
    for p in (os.path.join(ROOT, "..", "dist", JAR_NAME),
              os.path.join(ROOT, "build", "libs", JAR_NAME)):
        if os.path.isfile(p):
            return os.path.normpath(p)
    raise SystemExit("%s not found (build it or copy to dist/)" % JAR_NAME)


def changelog_section():
    text = read_text(os.path.join(PUB, "CHANGELOG.md"))
    start = text.find("## " + VERSION_NUMBER)
    if start == -1:
        return text.strip()
    end = text.find("\n## ", start + 1)
    return text[start:end if end != -1 else None].strip() + "\n"


def api(method, url, token, body=None, data=None, content_type=None):
    headers = {
        "Authorization": "Bearer " + token,
        "User-Agent": "Twinky4evrolet/draconicntm/" + VERSION_NUMBER,
        "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28",
    }
    if body is not None:
        data = json.dumps(body, ensure_ascii=False).encode("utf-8")
        headers["Content-Type"] = "application/json"
    elif content_type:
        headers["Content-Type"] = content_type
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=300) as resp:
            raw = resp.read()
            return json.loads(raw.decode("utf-8")) if raw else None
    except urllib.error.HTTPError as e:
        detail = e.read().decode("utf-8", "replace")
        raise RuntimeError("GitHub API error %s %s %s: %s" % (e.code, method, url, detail))


def main():
    token = os.environ.get("GH_TOKEN", "").strip()
    if not token:
        raise SystemExit("Set GH_TOKEN to a GitHub token with repo contents write access.")

    body = changelog_section()
    name = "Draconic NTM: Rad Shielding " + TAG
    release = None
    try:
        release = api("GET", "%s/repos/%s/releases/tags/%s" % (API, REPO, TAG), token)
        print("release already exists: id=%s" % release["id"])
    except RuntimeError as e:
        if "error 404" not in str(e):
            raise

    if release is None:
        release = api("POST", "%s/repos/%s/releases" % (API, REPO), token, body={
            "tag_name": TAG,
            "target_commitish": "main",
            "name": name,
            "body": body,
            "draft": False,
            "prerelease": False,
        })
        print("release created: id=%s url=%s" % (release["id"], release.get("html_url")))
    else:
        release = api("PATCH", "%s/repos/%s/releases/%s" % (API, REPO, release["id"]), token, body={
            "name": name,
            "body": body,
            "draft": False,
            "prerelease": False,
        })
        print("release updated: id=%s" % release["id"])

    for asset in release.get("assets", []):
        if asset.get("name") == JAR_NAME:
            api("DELETE", "%s/repos/%s/releases/assets/%s" % (API, REPO, asset["id"]), token)
            print("old asset removed: id=%s" % asset["id"])

    jar = find_jar()
    with open(jar, "rb") as f:
        blob = f.read()
    uploaded = api(
        "POST",
        "%s/repos/%s/releases/%s/assets?name=%s" % (UPLOADS, REPO, release["id"], JAR_NAME),
        token,
        data=blob,
        content_type="application/java-archive",
    )
    print("asset uploaded: %s (%s bytes) browser_download_url=%s" % (
        uploaded.get("name"), uploaded.get("size"), uploaded.get("browser_download_url")))
    print("done: " + release.get("html_url", ""))


if __name__ == "__main__":
    main()
