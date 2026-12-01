import os

def generate_svg():
    path = r'C:\Users\Tisse\deep-dive\java-kotlin\projects\pet-amber\docs\img\erd.svg'
    os.makedirs(os.path.dirname(path), exist_ok=True)

    W, H = 1600, 920
    # colors
    bg = '#0b1120'
    card_bg = '#12192b'
    card_border = '#334155'
    header_bg = '#1e293b'
    text_main = '#e2e8f0'
    text_muted = '#94a3b8'
    pk_color = '#22d3ee'
    uq_color = '#fbbf24'
    fk_color = '#f472b6'
    line_color = '#64748b'
    
    # ... build svg parts
    
    def esc(s):
        return s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
    
    parts = []
    parts.append(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">')
    parts.append(f'<rect width="{W}" height="{H}" fill="{bg}"/>')
    
    # Title
    parts.append(f'<text x="{W/2}" y="34" text-anchor="middle" fill="{text_main}" font-family="Segoe UI, Roboto, Helvetica, Arial, sans-serif" font-size="20" font-weight="bold">{esc("PET AMBER · SERVER ENTITY-RELATIONSHIP DIAGRAM (ERD)")}</text>')
    parts.append(f'<text x="{W/2}" y="56" text-anchor="middle" fill="#94a3b8" font-family="..." font-size="13">{esc(subtitle)}</text>')
    parts.append(f'<text x="{W/2}" y="76" text-anchor="middle" fill="#64748b" font-family="..." font-size="12">{esc(authors)}</text>')
    
    # Entity card function
    def entity_card(x, y, w, h, name, attrs):
        # attrs: list of (badge, label, type_or_note)
        # draw card
        parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="10" ry="10" fill="{card_bg}" stroke="{card_border}" stroke-width="2"/>')
        # header
        parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="34" rx="10" ry="10" fill="{header_bg}"/>')
        # header bottom straight line to avoid rounded bottom overlap? Actually rect with rx covers whole card, header rect overlaps. Better: header rect with no bottom radius? Simpler: draw full card rect, then header rect with same x,y,w,34 but no rx? It will cover top rounded corners. To keep rounded top, we can draw header rect with rx only top? SVG rect rx applies to all corners. Could draw header as rect x,y,w,34 with rx=10, then draw a rectangle over bottom edge to square it: rect x,y+34-? hmm.
        # Simpler: draw card body rect with rx=10, then header rect x,y,w,34 with rx=0 but positioned at top, it will square the top corners. Not ideal.
        # Alternative: draw card rect without header background, just a line under name. Or draw header as rect with rx=10 and then draw a rect over the bottom half of header to make it square: rect x, y+17, w, 17 fill header_bg. That squares bottom while keeping top rounded.
        parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="17" fill="{header_bg}"/>')
        parts.append(f'<rect x="{x}" y="{y+17}" width="{w}" height="17" fill="{header_bg}"/>') # this squares bottom? Actually two rects stacked make full header with top rounded? No, first rect has top rounded but bottom square, second rect has top square bottom square. Combined they look like header with top rounded. Good enough.
        # entity name
        parts.append(f'<text x="{x+12}" y="{y+23}" fill="{text_main}" font-family="..." font-size="14" font-weight="bold">{esc(name)}</text>')
        # attributes
        row_h = 22
        ay = y + 40
        for badge, label, note in attrs:
            # badge color
            if badge == 'PK':
                bcolor = pk_color
                btext = 'PK'
                tcolor = '#0b1120'
            elif badge.startswith('UQ'):
                bcolor = uq_color
                btext = badge
                tcolor = '#0b1120'
            elif badge.startswith('FK'):
                bcolor = fk_color
                btext = badge
                tcolor = '#0b1120'
            else:
                bcolor = 'none'
                btext = ''
                tcolor = text_main
            # badge pill
            if btext:
                parts.append(f'<rect x="{x+12}" y="{ay-14}" width="26" height="16" rx="8" fill="{bcolor}"/>')
                parts.append(f'<text x="{x+25}" y="{ay-3}" text-anchor="middle" fill="{tcolor}" font-family="..." font-size="11" font-weight="bold">{btext}</text>')
                lx = x + 44
            else:
                lx = x + 12
            parts.append(f'<text x="{lx}" y="{ay-3}" fill="{text_main}" font-family="Consolas, Monaco, monospace" font-size="12">{esc(label)}</text>')
            if note:
                parts.append(f'<text x="{x+w-12}" y="{ay-3}" text-anchor="end" fill="{text_muted}" font-family="Consolas, Monaco, monospace" font-size="11">{esc(note)}</text>')
            ay += row_h
    
    # Define attributes
    user_attrs = [
        ('PK', 'user_profile_id', ''),
        ('UQ1', 'external_key', ''),
        ('UQ2', 'oauth_key', ''),
        ('UQ3', 'email', ''),
        ('', 'display_name', ''),
        ('', 'avatar_url', ''),
        ('', 'phone_number', ''),
        ('', 'latitude', '(NULL)'),
        ('', 'longitude', '(NULL)'),
        ('', 'created', ''),
    ]
    alert_attrs = [
        ('PK', 'alert_id', ''),
        ('UQ1', 'external_key', ''),
        ('FK1', 'owner_id', '(user_profile)'),
        ('', 'pet_name', ''),
        ('', 'species', ''),
        ('', 'breed', ''),
        ('', 'color_markings', ''),
        ('', 'collar_description', ''),
        ('', 'is_microchipped', ''),
        ('', 'photo_url', '(Cloud)'),
        ('', 'last_seen_timestamp', ''),
        ('', 'last_seen_latitude', ''),
        ('', 'last_seen_longitude', ''),
        ('', 'last_seen_address', ''),
        ('', 'status', '(Enum)'),
        ('', 'resolution_notes', ''),
        ('', 'created', ''),
        ('', 'updated', ''),
    ]
    sighting_attrs = [
        ('PK', 'sighting_id', ''),
        ('UQ1', 'external_key', ''),
        ('FK1', 'alert_id', '(alert)'),
        ('FK2', 'spotter_id', '(user_profile)'),
        ('', 'photo_url', '(Cloud)'),
        ('', 'sighting_timestamp', ''),
        ('', 'latitude', ''),
        ('', 'longitude', ''),
        ('', 'location_description', ''),
        ('', 'direction', '(Enum)'),
        ('', 'direction_notes', ''),
        ('', 'notes', ''),
        ('', 'created', ''),
    ]
    
    entity_card(70, 140, 420, 400, 'USER_PROFILE', user_attrs)
    entity_card(960, 140, 570, 520, 'ALERT', alert_attrs)
    entity_card(515, 500, 520, 340, 'SIGHTING', sighting_attrs)