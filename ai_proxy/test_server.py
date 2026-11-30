import base64
import http.client
import io
import json
import threading
import unittest
from unittest import mock
import server


class FakeResponse(io.BytesIO):
    def __enter__(self): return self
    def __exit__(self, *args): self.close()


class ProxyTests(unittest.TestCase):
    def test_request_and_result(self):
        def opener(req, timeout):
            body = json.loads(req.data)
            self.assertEqual(body["model"], "deepseek-flash")
            self.assertTrue(body["messages"][0]["content"][1]["image_url"]["url"].startswith("data:image/jpeg;base64,"))
            value = {"name": "牛奶", "expiry": "2027-03-01", "visible_text": "品名：牛奶"}
            return FakeResponse(json.dumps({"choices": [{"message": {"content": json.dumps(value)}}]}).encode())
        photo = base64.b64encode(b"\xff\xd8\xffdemo").decode()
        self.assertEqual(server.analyze(photo, "test-key", opener)["expiry"], "2027-03-01")

    def test_invalid_dates_are_not_used(self):
        self.assertEqual(server.normalize_result({"expiry": "2027-02-30"})["expiry"], "")
        self.assertEqual(server.normalize_result({"expiry": "生产日期2027-01-01"})["expiry"], "")

    def test_invalid_image_and_missing_key(self):
        with self.assertRaises(ValueError): server.analyze("not base64", "test")
        with self.assertRaises(RuntimeError): server.analyze("", "")

    def test_invalid_result(self):
        with self.assertRaises(ValueError): server.normalize_result([])

    def test_recipe_request_and_normalization(self):
        def opener(req, timeout):
            body = json.loads(req.data)
            self.assertEqual(json.loads(body["messages"][1]["content"])["ingredients"], ["番茄", "鸡蛋"])
            value = {"recipes": [{"title": "番茄炒蛋", "ingredients": ["番茄", "鸡蛋"], "method": "炒熟"}]}
            return FakeResponse(json.dumps({"choices": [{"message": {"content": json.dumps(value)}}]}).encode())
        result = server.suggest_recipes(["番茄", "鸡蛋"], "test-key", opener)
        self.assertEqual(result["recipes"][0]["title"], "番茄炒蛋")
        with self.assertRaises(ValueError): server.suggest_recipes([], "test-key", opener)


class HttpTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.httpd = server.ThreadingHTTPServer(("127.0.0.1", 0), server.Handler)
        cls.thread = threading.Thread(target=cls.httpd.serve_forever, daemon=True)
        cls.thread.start()

    @classmethod
    def tearDownClass(cls):
        cls.httpd.shutdown()
        cls.httpd.server_close()
        cls.thread.join()

    def request(self, body, content_type="application/json"):
        conn = http.client.HTTPConnection("127.0.0.1", self.httpd.server_port, timeout=5)
        try:
            conn.request("POST", "/recognize", body, {"Content-Type": content_type})
            res = conn.getresponse()
            return res.status, json.loads(res.read())
        finally:
            conn.close()

    def test_http_success_with_mocked_provider(self):
        expected = {"name": "牛奶", "expiry": "2027-03-01", "visible_text": "品名：牛奶"}
        with mock.patch.dict(server.os.environ, {"DEEPSEEK_API_KEY": "test-key"}), mock.patch.object(server, "analyze", return_value=expected):
            status, payload = self.request(json.dumps({"image_base64": "fixture"}))
        self.assertEqual(status, 200)
        self.assertEqual(payload, expected)

    def test_missing_key_and_invalid_content_type(self):
        with mock.patch.dict(server.os.environ, {}, clear=True):
            status, payload = self.request(json.dumps({"image_base64": "fixture"}))
        self.assertEqual((status, payload["error"]), (503, "not_configured"))
        self.assertEqual(self.request("{}", "text/plain")[0], 400)

    def test_recipe_route_with_mocked_provider(self):
        expected = {"recipes": [{"title": "番茄炒蛋", "ingredients": ["番茄", "鸡蛋"], "method": "炒熟"}]}
        with mock.patch.dict(server.os.environ, {"DEEPSEEK_API_KEY": "test-key"}), mock.patch.object(server, "suggest_recipes", return_value=expected):
            conn = http.client.HTTPConnection("127.0.0.1", self.httpd.server_port, timeout=5)
            try:
                conn.request("POST", "/recipes", json.dumps({"ingredients": ["番茄"]}), {"Content-Type": "application/json"})
                res = conn.getresponse()
                self.assertEqual(res.status, 200)
                self.assertEqual(json.loads(res.read()), expected)
            finally:
                conn.close()


if __name__ == "__main__": unittest.main()
