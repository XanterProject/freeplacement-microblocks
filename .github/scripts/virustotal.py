"""Upload release files to VirusTotal and link the reports in the release notes.

Usage: python virustotal.py TAG   (env: VT_API_KEY, VT_TITLE, GH_TOKEN, GH_REPO)
"""
import hashlib
import json
import os
import re
import subprocess
import sys
import tempfile
import time
import uuid
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import Request, urlopen

API = "https://www.virustotal.com/api/v3"
START, END = "<!-- virustotal -->", "<!-- /virustotal -->"
DIRECT_LIMIT = 32 * 1000 * 1000  # bigger files need a one-time upload URL


def add_block(body, title, files):
    lines = [START, "### " + title, ""]
    lines += [f"- [{name}](https://www.virustotal.com/gui/file/{sha})" for name, sha in files]
    block = "\n".join(lines + [END])
    old = re.compile(re.escape(START) + ".*?" + re.escape(END), re.S)
    if old.search(body):
        return old.sub(lambda _: block, body, count=1)
    return body.rstrip() + "\n\n" + block if body.strip() else block


def make_api(key, opener=urlopen, sleep=time.sleep):
    def api(method, url, data=None, headers=None):
        for attempt in range(3):
            sleep(15)  # the free key allows 4 requests a minute
            request = Request(url, data=data, method=method,
                              headers={"x-apikey": key, **(headers or {})})
            try:
                with opener(request, timeout=600) as response:
                    return response.status, json.load(response)
            except HTTPError as error:
                if error.code == 404:
                    return 404, {}
                if error.code != 429:
                    raise RuntimeError(f"VirusTotal answered {error.code} to {method} {url}")
                if attempt < 2:
                    sleep(60)
        raise RuntimeError("VirusTotal request limit reached, run the workflow again later")
    return api


def ensure_uploaded(path, api):
    content = path.read_bytes()
    sha = hashlib.sha256(content).hexdigest()
    if api("GET", f"{API}/files/{sha}")[0] == 200:
        return sha
    url = API + "/files"
    if len(content) > DIRECT_LIMIT:
        url = api("GET", API + "/files/upload_url")[1]["data"]
    boundary = uuid.uuid4().hex
    head = (f"--{boundary}\r\n"
            f'Content-Disposition: form-data; name="file"; filename="{path.name}"\r\n'
            "Content-Type: application/octet-stream\r\n\r\n").encode()
    body = head + content + f"\r\n--{boundary}--\r\n".encode()
    status = api("POST", url, body, {"Content-Type": "multipart/form-data; boundary=" + boundary})[0]
    if status != 200:
        raise RuntimeError(f"upload of {path.name} failed with {status}")
    return sha


def gh(*args):
    return subprocess.run(["gh", *args], check=True, capture_output=True,
                          encoding="utf-8").stdout


def main(argv):
    tag = argv[0]
    key = os.environ.get("VT_API_KEY")
    if not key:
        print("::warning::VT_API_KEY is not set, VirusTotal scan skipped")
        return 0
    api = make_api(key)
    with tempfile.TemporaryDirectory() as folder:
        gh("release", "download", tag, "--dir", folder)
        files = [(p.name, ensure_uploaded(p, api)) for p in sorted(Path(folder).iterdir())]
        body = json.loads(gh("release", "view", tag, "--json", "body"))["body"].replace("\r\n", "\n")
        notes = Path(folder) / "notes.md"
        title = os.environ.get("VT_TITLE") or "Проверка VirusTotal"
        notes.write_text(add_block(body, title, files), encoding="utf-8")
        gh("release", "edit", tag, "--notes-file", str(notes))
    for name, sha in files:
        print(f"{name}: https://www.virustotal.com/gui/file/{sha}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
