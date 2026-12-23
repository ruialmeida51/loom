"""Reads Loom's rounded public totals for the website.

The database only stores rounded-down numbers, and stores nothing below ten households, so this has
no exact count to leak. The site is useful without them: any failure simply leaves them out.
"""
import http.client
import json
from pathlib import Path
import urllib.request

ROOT = Path(__file__).resolve().parents[1]
SMALLEST_MILESTONE = 10


def public_configuration():
    lines = (ROOT / 'config/loom-public.properties').read_text().splitlines()
    return dict(line.split('=', 1) for line in lines if '=' in line and not line.startswith('#'))


def is_milestone(value):
    return isinstance(value, int) and not isinstance(value, bool) and value >= SMALLEST_MILESTONE


def fetch_milestones(open_url=urllib.request.urlopen):
    """Returns {'households': 10, 'people': 20}, or None when there is nothing to show."""
    values = public_configuration()
    request = urllib.request.Request(
        values['SUPABASE_URL'].rstrip('/') + '/rest/v1/website_milestones?select=households,people',
        headers={'apikey': values['SUPABASE_PUBLISHABLE_KEY']},
    )
    try:
        with open_url(request, timeout=30) as response:
            rows = json.load(response)
    except (OSError, ValueError, http.client.HTTPException) as error:
        print(f'Building without milestones: {error}')
        return None
    if not isinstance(rows, list) or len(rows) != 1 or not isinstance(rows[0], dict):
        return None
    totals = {key: rows[0].get(key) for key in ('households', 'people')}
    return totals if all(map(is_milestone, totals.values())) else None
