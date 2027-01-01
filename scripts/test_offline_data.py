#!/usr/bin/env python3
import gzip
import json
import subprocess
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BUILDER = ROOT / "scripts" / "build_offline_data.py"
SAMPLE = """<?xml version="1.0" encoding="UTF-8"?>
<osm version="0.6" generator="offline-data-test">
  <node id="1" lat="25.300000" lon="82.900000">
    <tag k="name" v="Sample Temple"/>
    <tag k="amenity" v="place_of_worship"/>
  </node>
  <node id="2" lat="25.301000" lon="82.901000"/>
  <node id="3" lat="25.302000" lon="82.902000"/>
  <way id="10">
    <nd ref="1"/><nd ref="2"/><nd ref="3"/>
    <tag k="highway" v="footway"/>
    <tag k="name" v="Sample Walk"/>
    <tag k="oneway:foot" v="yes"/>
  </way>
</osm>
"""

with tempfile.TemporaryDirectory() as tmp:
    folder = Path(tmp)
    source = folder / "sample.osm"
    graph = folder / "graph.json.gz"
    places = folder / "places.json"
    source.write_text(SAMPLE, encoding="utf-8")
    subprocess.run(
        ["python3", str(BUILDER), str(source), "--graph", str(graph), "--places", str(places)],
        check=True,
    )
    with gzip.open(graph, "rt", encoding="utf-8") as stream:
        data = json.load(stream)
    place_data = json.loads(places.read_text(encoding="utf-8"))
    assert len(data["nodes"]) == 3, data
    assert len(data["ways"]) == 1, data
    assert len(data["ways"][0]["n"]) == 3, data
    assert data["ways"][0]["footOneWay"] == "yes", data
    assert any(p["name"] == "Sample Temple" for p in place_data["places"]), place_data
print("Offline OSM graph and POI builder test passed.")
