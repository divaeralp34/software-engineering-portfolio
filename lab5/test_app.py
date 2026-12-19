import unittest
from contextlib import redirect_stdout
from io import StringIO

from app import app, subscribers


class PublishSubscribeTests(unittest.TestCase):
    def setUp(self):
        self.client = app.test_client()
        subscribers.clear()

    def test_add_subscriber(self):
        response = self.client.post(
            "/add-subscriber",
            json={"name": "Grace", "URI": "http://grace.example.com"},
        )
        self.assertEqual(response.status_code, 200)
        self.assertEqual(subscribers["Grace"], "http://grace.example.com")

    def test_add_subscriber_requires_name_and_uri(self):
        response = self.client.post(
            "/add-subscriber",
            json={"name": "Grace"},
        )
        self.assertEqual(response.status_code, 400)

    def test_list_subscribers(self):
        subscribers["Ada"] = "http://ada.example.com"
        response = self.client.get("/list-subscribers")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(
            response.get_json(),
            {"Ada": "http://ada.example.com"},
        )

    def test_delete_subscriber(self):
        subscribers["Grace"] = "http://grace.example.com"
        response = self.client.delete(
            "/delete-subscriber",
            json={"name": "Grace"},
        )
        self.assertEqual(response.status_code, 200)
        self.assertNotIn("Grace", subscribers)

    def test_delete_missing_subscriber(self):
        response = self.client.delete(
            "/delete-subscriber",
            json={"name": "Bob"},
        )
        self.assertEqual(response.status_code, 404)

    def test_update_subject_and_notify(self):
        subscribers["Ada"] = "http://ada.example.com"
        output = StringIO()

        with redirect_stdout(output):
            response = self.client.post(
                "/update-and-notify",
                json={"subject-update": "Buy IBM"},
            )

        self.assertEqual(response.status_code, 200)
        self.assertIn("You updated the subject to: Buy IBM", output.getvalue())
        self.assertIn("Notifying Ada at http://ada.example.com", output.getvalue())


if __name__ == "__main__":
    unittest.main(verbosity=2)
