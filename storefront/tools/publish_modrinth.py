#!/usr/bin/env python3
"""Publishes Draconic NTM: Rad Shielding to Modrinth.

Usage:
    MODRINTH_TOKEN=<personal access token> python3 tools/publish_modrinth.py

Token scopes needed: PROJECT_CREATE, PROJECT_WRITE, VERSION_CREATE
(Modrinth UI: Create projects, Write projects, Create versions).

The script is resumable:
  1. If the project (slug from publishing/modrinth/project.json) does not exist yet,
     it is created as a draft with icon + description (Modrinth requires this flow).
  2. If version 1.1.0 is not published yet, it is uploaded from draconicntm-1.1.0.jar
     (dist/ or build/libs/) with publishing/modrinth/version.json + changelog.
  3. The draft project is submitted for moderation review (requested_status=approved).

Stdlib only.
"""
import json
import os
import secrets
import sys
import urllib.error
import urllib.request

API = "https://api.modrinth.com/v2"
HERE = os.path.dirname(os.path.abspath(__file__))
PUB = os.path.normpath(os.path.join(HERE, "..", "publishing"))
ROOT = os.path.normpath(os.path.join(HERE, "..", ".."))  # Addon repo root (jar: build/libs or ../dist)
USER_AGENT = "Twinky4evrolet/draconicntm/1.2.0 (github.com/Twinky4evrolet/draconicntm)"
VERSION_NUMBER = "1.2.0"


class ApiError(RuntimeError):
    def __init__(self, code, method, url, body):
        super().__init__("Modrinth API error %s %s %s: %s" % (code, method, url, body))
        self.code = code
        self.body = body


def read_text(path):
    with open(path, "r", encoding="utf-8") as f:
        return f.read()


def load_json_stripped(path):
    data = json.loads(read_text(path))
    return {k: v for k, v in data.items() if not k.startswith("_")}


def request(method, path, token, json_body=None, data=None, content_type=None):
    url = path if path.startswith("http") else API + path
    headers = {"Authorization": token, "User-Agent": USER_AGENT, "Accept": "application/json"}
    if json_body is not None:
        data = json.dumps(json_body, ensure_ascii=False).encode("utf-8")
        headers["Content-Type"] = "application/json"
    elif content_type:
        headers["Content-Type"] = content_type
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=120) as resp:
            body = resp.read()
            return json.loads(body.decode("utf-8")) if body else None
    except urllib.error.HTTPError as e:
        detail = e.read().decode("utf-8", "replace")
        raise ApiError(e.code, method, url, detail)


def multipart(fields, files):
    """fields: dict[str,str]; files: list of (name, filename, content_type, bytes)."""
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


def find_jar():
    for p in (os.path.join(ROOT, "..", "dist", "draconicntm-%s.jar" % VERSION_NUMBER),
              os.path.join(ROOT, "build", "libs", "draconicntm-%s.jar" % VERSION_NUMBER)):
        if os.path.isfile(p):
            return os.path.normpath(p)
    raise SystemExit("draconicntm-%s.jar not found (build it or copy to dist/)" % VERSION_NUMBER)


def ensure_project(token, proj_file):
    """Creates the draft project if it doesn't exist yet; returns (project, created)."""
    proj = load_json_stripped(proj_file)
    slug = proj["slug"]
    try:
        existing = request("GET", "/project/" + slug, token)
        print("project already exists:", existing.get("slug"), "id=" + existing["id"],
              "status=" + str(existing.get("status")))
        return existing, False
    except ApiError as e:
        if e.code != 404:
            raise

    body = read_text(os.path.join(PUB, "modrinth", proj.pop("body_file")))
    for k in ("loaders", "game_versions"):
        proj.pop(k, None)  # project-level API does not take these
    for k in ("wiki_url", "discord_url", "issues_url", "source_url"):
        if not proj.get(k):
            proj.pop(k, None)
    proj["body"] = body
    proj["is_draft"] = True  # Modrinth requires projects to be created as drafts first
    proj["requested_status"] = "approved"
    proj["initial_versions"] = []

    icon_path = os.path.join(PUB, "icon.png")
    with open(icon_path, "rb") as f:
        icon_blob = f.read()
    payload, ctype = multipart(
        {"data": json.dumps(proj, ensure_ascii=False)},
        [("icon", "icon.png", "image/png", icon_blob)],
    )
    project = request("POST", "/project", token, data=payload, content_type=ctype)
    print("project created:", project.get("slug"), "id=" + project["id"],
          "status=" + str(project.get("status")))
    return project, True


def ensure_version(token, project):
    """Uploads the configured version if not present yet; returns the version."""
    pid = project["id"]
    try:
        versions = request("GET", "/project/%s/version" % pid, token)
        for v in versions:
            if v.get("version_number") == VERSION_NUMBER:
                print("version already exists:", v.get("name"), "id=" + v["id"], "status=" + str(v.get("status")))
                return v
    except ApiError as e:
        if e.code != 404:
            raise

    ver = load_json_stripped(os.path.join(PUB, "modrinth", "version.json"))
    changelog_file = ver.pop("changelog_file", None)
    ver["project_id"] = pid
    if changelog_file:
        text = read_text(os.path.join(PUB, "modrinth", changelog_file))
        start = text.find("\n## " + VERSION_NUMBER)
        if start != -1:
            text = text[start + 1:]
            end = text.find("\n## ", 1)
            if end != -1:
                text = text[:end]
        ver["changelog"] = text.strip() + "\n"
    jar = find_jar()
    with open(jar, "rb") as f:
        jar_blob = f.read()
    payload, ctype = multipart(
        {"data": json.dumps(ver, ensure_ascii=False)},
        [("file", os.path.basename(jar), "application/java-archive", jar_blob)],
    )
    version = request("POST", "/version", token, data=payload, content_type=ctype)
    print("version created:", version.get("name"), "id=" + version.get("id", "?"),
          "status=" + str(version.get("status")))
    return version


def submit_for_review(token, project):
    if project.get("status") != "draft":
        print("project status is '%s' (not draft), skipping submit" % project.get("status"))
        return
    request("PATCH", "/project/%s" % project["id"], token, json_body={"status": "processing"})
    after = request("GET", "/project/" + project["slug"], token)
    print("submitted for review: status=%s requested_status=%s" % (after.get("status"), after.get("requested_status")))


def main():
    token = os.environ.get("MODRINTH_TOKEN", "").strip()
    if not token:
        raise SystemExit("Set MODRINTH_TOKEN to a Modrinth personal access token.")

    proj_file = os.path.join(PUB, "modrinth", "project.json")
    project, created = ensure_project(token, proj_file)
    version = ensure_version(token, project)
    submit_for_review(token, project)

    slug = project.get("slug", "draconicntm")
    print("done: https://modrinth.com/mod/%s/version/%s" % (slug, version.get("version_number", VERSION_NUMBER)))


if __name__ == "__main__":
    main()
