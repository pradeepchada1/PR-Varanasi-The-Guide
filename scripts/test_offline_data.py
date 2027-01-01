#!/usr/bin/env python3
import gzip
import json
import subprocess
import struct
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
    graph = folder / "graph.bin.gz"
    places = folder / "places.json"
    source.write_text(SAMPLE, encoding="utf-8")
    subprocess.run(
        ["python3", str(BUILDER), str(source), "--graph", str(graph), "--places", str(places)],
        check=True,
    )
    with gzip.open(graph, "rb") as stream:
        assert stream.read(4) == b"VWG1"
        node_count, edge_count = struct.unpack(">II", stream.read(8))
        node_data = [struct.unpack(">ii", stream.read(8)) for _ in range(node_count)]
        edges = [struct.unpack(">iif", stream.read(12)) for _ in range(edge_count)]
    place_data = json.loads(places.read_text(encoding="utf-8"))
    assert node_count == 3, node_data
    assert edge_count == 2, edges
    assert [(e[0], e[1]) for e in edges] == [(0, 1), (1, 2)], edges
    assert any(p["name"] == "Sample Temple" for p in place_data["places"]), place_data
print("Offline OSM graph and POI builder test passed.")
