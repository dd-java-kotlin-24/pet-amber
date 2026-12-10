import html
import os
from pathlib import Path

SVG_HEADER = """<?xml version="1.0" encoding="UTF-8"?>
<svg width="1600" height="920" viewBox="0 0 1600 920"
     xmlns="http://www.w3.org/2000/svg"
     style="background:#1e1e1e;font-family:Arial,Helvetica,sans-serif;">
  <defs>
    <marker id="crowFoot" viewBox="0 0 10 10" refX="0" refY="5"
            markerWidth="6" markerHeight="6" orient="auto">
      <path d="M0,0 L10,5 L0,10 Z" fill="#ff69b4"/>
    </marker>
    <marker id="arrowHead" viewBox="0 0 10 10" refX="10" refY="5"
            markerWidth="6" markerHeight="6" orient="auto">
      <path d="M0,0 L10,5 L0,10 Z" fill="#00ffff"/>
    </marker>
  </defs>
"""

SVG_FOOTER = "</svg>\n"

# badge colors
BADGE_COLORS = {
    "PK": "#00ffff",   # cyan
    "UQ1": "#ffbf00",  # amber
    "UQ2": "#ffbf00",
    "UQ3": "#ffbf00",
    "FK1": "#ff69b4",  # pink
    "FK2": "#ff69b4",
}

def _badge_svg(badge_type: str, x: int, y: int) -> str:
    if not badge_type:
        return ""
    color = BADGE_COLORS.get(badge_type, "#888")
    txt = html.escape(badge_type)
    return (
        f'<rect x="{x}" y="{y}" width="30" height="16" rx="3" fill="{color}" />'
        f'<text x="{x+15}" y="{y+12}" fill="#000" font-size="10" text-anchor="middle">{txt}</text>'
    )

def _entity_svg(name: str, x: int, y: int, attrs: list) -> str:
    # calculate height
    line_h = 22
    header_h = 30
    height = header_h + line_h * len(attrs) + 10
    width = 300
    parts = [
        f'<rect x="{x}" y="{y}" width="{width}" height="{height}" rx="8" fill="#2b2b2b" stroke="#555"/>',
        f'<text x="{x+15}" y="{y+22}" fill="#fff" font-size="16" font-weight="bold">{name}</text>',
    ]
    for i, (badge, field) in enumerate(attrs):
        line_y = y + header_h + i * line_h
        parts.append(_badge_svg(badge, x + 10, line_y))
        parts.append(
            f'<text x="{x+50}" y="{line_y+12}" fill="#fff" font-size="12">{html.escape(field)}</text>'
        )
    return "\n".join(parts)

def _connector_svg(x1, y1, x2, y2, label, marker="crowFoot", dx=0, dy=-8) -> str:
    # simple straight line with marker at target
    mid_x = (x1 + x2) / 2 + dx
    mid_y = (y1 + y2) / 2 + dy
    return (
        f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="#ff69b4" stroke-width="2" '
        f'marker-end="url(#{marker})"/>\n'
        f'<text x="{mid_x}" y="{mid_y}" fill="#fff" font-size="12" text-anchor="middle">{html.escape(label)}</text>'
    )

def generate_svg() -> None:
    out_path = Path(r"C:\Users\Tisse\deep-dive\java-kotlin\projects\pet-amber\docs\img\erd.svg")
    out_path.parent.mkdir(parents=True, exist_ok=True)

    svg_parts = [SVG_HEADER]

    # Title and subtitle
    svg_parts.append(
        '<text x="800" y="40" fill="#fff" font-size="24" text-anchor="middle" font-weight="bold">'
        'PET AMBER · SERVER ENTITY-RELATIONSHIP DIAGRAM (ERD)</text>'
    )
    svg_parts.append(
        '<text x="800" y="70" fill="#bbb" font-size="14" text-anchor="middle">'
        'PostgreSQL 3NF Relational Architecture • Spring Data JPA / Kotlin • Path B (3 Entities)</text>'
    )

    # Entities
    user_attrs = [
        ("PK", "user_profile_id"),
        ("UQ1", "external_key"),
        ("UQ2", "oauth_key"),
        ("UQ3", "email"),
        ("", "display_name"),
        ("", "avatar_url"),
        ("", "phone_number"),
        ("", "created"),
    ]
    alert_attrs = [
        ("PK", "alert_id"),
        ("UQ1", "external_key"),
        ("FK1", "owner_id (user_profile)"),
        ("", "pet_name"),
        ("", "species"),
        ("", "breed"),
        ("", "color_markings"),
        ("", "collar_description"),
        ("", "is_microchipped"),
        ("", "photo_url (Cloud)"),
        ("", "status (Enum)"),
        ("", "resolution_notes"),
        ("", "created"),
        ("", "updated"),
    ]
    sighting_attrs = [
        ("PK", "sighting_id"),
        ("UQ1", "external_key"),
        ("FK1", "alert_id (alert)"),
        ("FK2", "spotter_id (user_profile)"),
        ("", "photo_url (Cloud)"),
        ("", "timestamp"),
        ("", "latitude"),
        ("", "longitude"),
        ("", "address"),
        ("", "location_description"),
        ("", "direction (Enum)"),
        ("", "direction_notes"),
        ("", "notes"),
        ("", "created"),
    ]

    svg_parts.append(_entity_svg("USER_PROFILE", 70, 140, user_attrs))
    svg_parts.append(_entity_svg("ALERT", 1020, 140, alert_attrs))
    svg_parts.append(_entity_svg("SIGHTING", 540, 520, sighting_attrs))

    # Connectors (edge-to-edge so lines and labels never cross entity boxes)
    # USER_PROFILE -> ALERT
    svg_parts.append(_connector_svg(
        370, 250, 1020, 250,
        "owns (1 : 0..*)"
    ))
    # ALERT -> SIGHTING
    svg_parts.append(_connector_svg(
        1020, 380, 840, 580,
        "tracks (1 : 0..*)",
        dx=-42, dy=-8
    ))
    # USER_PROFILE -> SIGHTING
    svg_parts.append(_connector_svg(
        370, 320, 540, 560,
        "spots (1 : 0..*)",
        dx=38, dy=-8
    ))

    # Relational Architecture & Notation Key box
    key_x, key_y, key_w, key_h = 70, 480, 400, 260
    svg_parts.append(
        f'<rect x="{key_x}" y="{key_y}" width="{key_w}" height="{key_h}" rx="8" fill="#2b2b2b" stroke="#555"/>'
    )
    key_lines = [
        "RELATIONAL ARCHITECTURE & NOTATION KEY",
        "",
        "PK  – Primary Key (cyan badge, un-numbered)",
        "UQ1 – Unique Constraint 1 (amber badge)",
        "UQ2 – Unique Constraint 2 (amber badge)",
        "UQ3 – Unique Constraint 3 (amber badge)",
        "FK1 – Foreign Key 1 (pink badge)",
        "FK2 – Foreign Key 2 (pink badge)",
        "",
        "Option A – Direct cloud photo URLs",
        "PostgreSQL 16+ / H2",
        "Spring Data JPA / Kotlin",
    ]
    for i, line in enumerate(key_lines):
        weight = ' font-weight="bold" font-size="13"' if i == 0 else ' font-size="12"'
        svg_parts.append(
            f'<text x="{key_x+15}" y="{key_y+28 + i*18}" fill="#fff"{weight}>{html.escape(line)}</text>'
        )

    svg_parts.append(SVG_FOOTER)

    out_path.write_text("\n".join(svg_parts), encoding="utf-8")

if __name__ == "__main__":
    generate_svg()