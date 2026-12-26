"""Black-box tests shared by both stacks. Run against the local training server only."""
import json
import unittest
from urllib.request import Request, urlopen
from urllib.error import HTTPError


def api(path, method="GET"):
    try:
        with urlopen(Request("http://127.0.0.1:8765/api/" + path, method=method), timeout=5) as r:
            return r.status, json.loads(r.read() or b"null")
    except HTTPError as e:
        return e.code, None


class MovieTests(unittest.TestCase):
    """Exercise routing, validation and database effects over HTTP without framework internals."""
    def test_search(self):
        self.assertEqual(api("movies/?q=%20mOoN%20"), (200, [
            {"id": 1, "title": "Moon Harbor", "year": 2000},
            {"id": 2, "title": "Moon Road", "year": 2010}]))

    def test_bounds(self):
        self.assertEqual(api("movies/?min_year=2010&max_year=2010"),
                         (200, [{"id": 2, "title": "Moon Road", "year": 2010}]))

    def test_invalid(self):
        self.assertEqual(api("movies/?min_year=2020&max_year=2000")[0], 400)
        self.assertEqual(api("movies/?max_year=oops")[0], 400)

    def test_missing(self):
        self.assertEqual(api("watchlist/999/", "POST")[0], 404)

    def test_save(self):
        path = "watchlist/1/"
        api(path, "DELETE")
        self.addCleanup(api, path, "DELETE")
        self.assertEqual(api(path, "POST")[0], 201)
        self.assertIn(1, api("watchlist/")[1])
        self.assertEqual(api(path, "POST")[0], 409)

    def test_remove(self):
        path = "watchlist/2/"
        api(path, "DELETE")
        self.addCleanup(api, path, "DELETE")
        self.assertEqual(api(path, "POST")[0], 201)
        self.assertEqual(api(path, "DELETE")[0], 204)
        self.assertNotIn(2, api("watchlist/")[1])
        self.assertEqual(api(path, "DELETE")[0], 404)


if __name__ == "__main__":
    unittest.main(verbosity=2)
