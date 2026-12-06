"""Provider-neutral matching prototype for authorised IPTV EPG records."""
import re
import unicodedata
from datetime import datetime, timedelta

def normalize(value):
    value = unicodedata.normalize("NFKD", value.casefold())
    return " ".join(re.findall(r"[a-z0-9]+", value))

def contains_team(title, aliases):
    title = " " + normalize(title) + " "
    return any(" " + normalize(alias) + " " in title for alias in aliases if normalize(alias))

def match_event(event, programmes):
    kickoff = datetime.fromisoformat(event["start"])
    if kickoff.utcoffset() is None:
        raise ValueError("Timezone required")
    matches = []
    for programme in programmes:
        start = datetime.fromisoformat(programme["start"])
        end = datetime.fromisoformat(programme["end"])
        if start.utcoffset() is None or end.utcoffset() is None:
            continue
        if end <= start or not start - timedelta(minutes=15) <= kickoff < end:
            continue
        if contains_team(programme["title"], event["home_aliases"]) and contains_team(programme["title"], event["away_aliases"]):
            matches.append(programme)
    return sorted(matches, key=lambda p: abs((datetime.fromisoformat(p["start"]) - kickoff).total_seconds()))
