
import unittest
from app import app


class TestFactorsEndpoint(unittest.TestCase):

    def setUp(self):
        app.config['TESTING'] = True
        self.client = app.test_client()

    def test_composite_number(self):
        response = self.client.post(
            '/factors', json={'inINT': 12}
        )
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_json(), [1, 2, 2, 3])

    def test_prime_number(self):
        response = self.client.post(
            '/factors', json={'inINT': 13}
        )
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_json(), [13])

    def test_power_of_two(self):
        response = self.client.post(
            '/factors', json={'inINT': 8}
        )
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_json(), [1, 2, 2, 2])

    def test_missing_input(self):
        response = self.client.post('/factors', json={})
        self.assertEqual(response.status_code, 400)

    def test_invalid_input(self):
        response = self.client.post(
            '/factors', json={'inINT': 'twelve'}
        )
        self.assertEqual(response.status_code, 400)


if __name__ == '__main__':
    unittest.main()
