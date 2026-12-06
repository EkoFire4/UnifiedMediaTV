import unittest
from sports.event_matching import match_event, contains_team

class EventMatchingTests(unittest.TestCase):
    def setUp(self):
        self.event = dict(start="2026-12-06T15:00:00+00:00", home_aliases=["Arsenal"], away_aliases=["Chelsea"])
    def programme(self, title, start="2026-12-06T14:45:00+00:00", end="2026-12-06T17:00:00+00:00"):
        return dict(title=title, start=start, end=end)
    def test_matching_broadcasts(self):
        a = self.programme("Arsenal v Chelsea")
        b = self.programme("Chelsea vs Arsenal", "2026-12-06T16:00:00+01:00")
        self.assertEqual(match_event(self.event, [a,b]), [b,a])
    def test_unrelated_and_expired(self):
        self.assertEqual(match_event(self.event, [self.programme("Arsenal v Everton"), self.programme("Arsenal v Chelsea", "2026-12-06T10:00:00+00:00", "2026-12-06T12:00:00+00:00")]), [])
    def test_word_boundary(self):
        self.assertFalse(contains_team("Manchester United", ["Man"]))
    def test_naive_programme(self):
        self.assertEqual(match_event(self.event, [self.programme("Arsenal v Chelsea", "2026-12-06T15:00:00")]), [])
    def test_naive_fixture(self):
        self.event["start"] = "2026-12-06T15:00:00"
        with self.assertRaises(ValueError):
            match_event(self.event, [])

if __name__ == "__main__":
    unittest.main()
