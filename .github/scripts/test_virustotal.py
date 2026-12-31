import os
import tempfile
import unittest
from pathlib import Path
from unittest import mock
from urllib.error import HTTPError

import virustotal as vt

SHA = "a" * 64


class FakeApi:
    def __init__(self, known):
        self.known = known
        self.calls = []

    def __call__(self, method, url, data=None, headers=None):
        self.calls.append((method, url))
        if method == "GET" and url.endswith("/files/upload_url"):
            return 200, {"data": "https://upload.example/abc"}
        if method == "GET":
            return (200 if self.known else 404), {}
        return 200, {}


def temp_file(size):
    f = tempfile.NamedTemporaryFile(delete=False)
    f.truncate(size)
    f.close()
    return Path(f.name)


class Block(unittest.TestCase):
    def test_block_appended(self):
        out = vt.add_block("Notes", "Title", [("a.zip", SHA)])
        self.assertTrue(out.startswith("Notes"))
        self.assertIn("### Title", out)
        self.assertIn("https://www.virustotal.com/gui/file/" + SHA, out)

    def test_block_replaced(self):
        once = vt.add_block("Notes", "T", [("a.zip", SHA)])
        self.assertEqual(vt.add_block(once, "T", [("a.zip", SHA)]), once)

    def test_text_after_block_kept(self):
        once = vt.add_block("Notes", "T", [("a.zip", SHA)]) + "\nTail\n"
        out = vt.add_block(once, "T", [("a.zip", "b" * 64)])
        self.assertIn("Tail", out)
        self.assertNotIn(SHA, out)


class Upload(unittest.TestCase):
    def test_known_file_not_uploaded(self):
        api = FakeApi(known=True)
        vt.ensure_uploaded(temp_file(10), api)
        self.assertEqual([m for m, _ in api.calls], ["GET"])

    def test_small_file_posted_to_files(self):
        api = FakeApi(known=False)
        vt.ensure_uploaded(temp_file(10), api)
        self.assertEqual(api.calls[-1], ("POST", vt.API + "/files"))

    def test_large_file_uses_upload_url(self):
        api = FakeApi(known=False)
        vt.ensure_uploaded(temp_file(32 * 1000 * 1000 + 1), api)
        self.assertEqual(api.calls[-2], ("GET", vt.API + "/files/upload_url"))
        self.assertEqual(api.calls[-1], ("POST", "https://upload.example/abc"))


class Api(unittest.TestCase):
    def test_429_retried_then_fails(self):
        tries = []

        def opener(request, timeout=None):
            tries.append(1)
            raise HTTPError(request.full_url, 429, "slow down", {}, None)

        api = vt.make_api("k", opener=opener, sleep=lambda s: None)
        with self.assertRaises(RuntimeError):
            api("GET", vt.API + "/files/x")
        self.assertEqual(len(tries), 3)


class Main(unittest.TestCase):
    def test_no_key_exits_zero(self):
        with mock.patch.dict(os.environ, {}, clear=True), mock.patch.object(vt.subprocess, "run") as run:
            self.assertEqual(vt.main(["v1"]), 0)
        run.assert_not_called()


class Workflow(unittest.TestCase):
    def test_workflow_passes_title(self):
        workflow = Path(__file__).parents[1] / "workflows" / "virustotal.yml"
        self.assertRegex(workflow.read_text(encoding="utf-8"),
                         r"(?m)^ +VT_TITLE: (Проверка VirusTotal|VirusTotal scan)$")


if __name__ == "__main__":
    unittest.main()
