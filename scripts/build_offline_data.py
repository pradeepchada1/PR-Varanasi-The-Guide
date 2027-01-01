#!/usr/bin/env python3
"""Build compact, offline walking graph and searchable OSM place records."""
import argparse
import gzip
import json
import math
import xml.etree.ElementTree as ET
from datetime import datetime, timezone

WALKABLE = {
    "residential", "living_street", "service", "unclassified", "tertiary",
    "pedestrian", "footway", "path", "steps", "cycleway", "track",
    "bridleway", "road", "corridor", "platform"
}
RESTRICTED_HIGHWAYS = {"motorway", "motorway_link", "trunk", "trunk_link"}
POI_KEYS = {
    "amenity": {"place_of_worship", "hospital", "clinic", "toilets", "drinking_water", "bus_station", "ferry_terminal"},
    "tourism": {"attraction", "museum", "viewpoint", "information", "hotel", "guest_house"},
    "historic": None,
    "railway": {"station", "halt", "subway_entrance"},
    "aeroway": {"aerodrome", "terminal"},
    "public_transport": {"station", "platform", "stop_position"},
    "natural": {"peak", "spring"}
}

def category(tags):
    for key, values in POI_KEYS.items():
        value = tags.get(key)
        if value and (values is None or value in values):
            return key if values is None else value
    return None

def coords_of_refs(refs, nodes):
    points = [nodes[r] for r in refs if r in nodes]
    if not points:
        return None
    return (sum(p[0] for p in points) / len(points), sum(p[1] for p in points) / len(points))

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("osm_xml")
    parser.add_argument("--graph", default="varanasi-walking-graph.json.gz")
    parser.add_argument("--places", default="varanasi-places.json")
    args = parser.parse_args()

    nodes = {}
    ways = []
    places = []
    for _, elem in ET.iterparse(args.osm_xml, events=("end",)):
        if elem.tag == "node":
            node_id = int(elem.attrib["id"])
            lat = float(elem.attrib["lat"])
            lon = float(elem.attrib["lon"])
            tags = {x.attrib.get("k", ""): x.attrib.get("v", "") for x in elem.findall("tag") if x.attrib.get("k")}
            nodes[node_id] = (lat, lon)
            name = tags.get("name") or tags.get("name:en") or tags.get("name:hi")
            cat = category(tags)
            if name and cat:
                places.append({"name": name, "lat": round(lat, 6), "lon": round(lon, 6), "category": cat, "source": "OpenStreetMap"})
        elif elem.tag == "way":
            refs = [int(x.attrib["ref"]) for x in elem.findall("nd") if x.attrib.get("ref")]
            tags = {x.attrib.get("k", ""): x.attrib.get("v", "") for x in elem.findall("tag") if x.attrib.get("k")}
            name = tags.get("name") or tags.get("name:en") or tags.get("name:hi")
            cat = category(tags)
            if name and cat:
                center = coords_of_refs(refs, nodes)
                if center:
                    places.append({"name": name, "lat": round(center[0], 6), "lon": round(center[1], 6), "category": cat, "source": "OpenStreetMap"})
            highway = tags.get("highway", "")
            foot = tags.get("foot", "")
            access = tags.get("access", "")
            if (highway in WALKABLE or (highway in RESTRICTED_HIGHWAYS and (foot in {"yes", "designated", "permissive"} or tags.get("sidewalk") in {"yes", "both", "left", "right"}))) and access not in {"no", "private"} and foot not in {"no", "private"} and tags.get("foot:access") not in {"no", "private"} and tags.get("service") != "driveway":
                if len(refs) >= 2:
                    ways.append((refs, {
                        "h": highway,
                        "name": name or "",
                        "surface": tags.get("surface", ""),
                        "lit": tags.get("lit", ""),
                        "steps": highway == "steps",
                        "footOneWay": tags.get("oneway:foot", tags.get("foot:oneway", ""))
                    }))
        if elem.tag in ("node", "way", "relation"):
            elem.clear()

    used = set()
    for refs, _ in ways:
        used.update(r for r in refs if r in nodes)
    ordered_ids = sorted(used)
    index = {node_id: i for i, node_id in enumerate(ordered_ids)}
    graph_nodes = [[round(nodes[n][0] * 1_000_000), round(nodes[n][1] * 1_000_000)] for n in ordered_ids]
    graph_ways = []
    for refs, tags in ways:
        path = [index[r] for r in refs if r in index]
        if len(path) >= 2:
            item = dict(tags)
            item["n"] = path
            graph_ways.append(item)

    graph = {
        "version": 1,
        "profile": "walking",
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "source": "OpenStreetMap contributors; ODbL 1.0",
        "nodes": graph_nodes,
        "ways": graph_ways
    }
    with gzip.open(args.graph, "wt", encoding="utf-8", compresslevel=9) as out:
        json.dump(graph, out, separators=(",", ":"), ensure_ascii=False)
    places.sort(key=lambda p: (p["category"], p["name"].casefold()))
    unique = {}
    for p in places:
        unique[(p["name"].casefold(), round(p["lat"], 5), round(p["lon"], 5))] = p
    place_data = {
        "version": 1,
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "source": "OpenStreetMap contributors; ODbL 1.0",
        "places": list(unique.values())
    }
    with open(args.places, "w", encoding="utf-8") as out:
        json.dump(place_data, out, separators=(",", ":"), ensure_ascii=False)
    print(f"Graph: {len(graph_nodes)} nodes, {len(graph_ways)} ways")
    print(f"Places: {len(place_data['places'])} named records")

if __name__ == "__main__":
    main()
