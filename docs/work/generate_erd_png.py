import os
from PIL import Image, ImageDraw, ImageFont

def generate_png():
    width = 1600
    height = 920
    img = Image.new("RGBA", (width, height), (11, 17, 32, 255))
    draw = ImageDraw.Draw(img)

    try:
        font_title = ImageFont.truetype("arial.ttf", 26)
        font_subtitle = ImageFont.truetype("arial.ttf", 13)
        font_header = ImageFont.truetype("arialbd.ttf", 14)
        font_body_bold = ImageFont.truetype("arialbd.ttf", 11)
        font_body = ImageFont.truetype("arial.ttf", 11)
        font_small = ImageFont.truetype("arial.ttf", 10)
    except Exception:
        font_title = font_subtitle = font_header = font_body_bold = font_body = font_small = ImageFont.load_default()

    # Title & Subtitle
    draw.text((800, 28), "PET AMBER · SERVER ENTITY-RELATIONSHIP DIAGRAM (ERD)", fill=(248, 250, 252), font=font_title, anchor="mt")
    draw.text((800, 62), "PostgreSQL 3NF Relational Architecture • Spring Data JPA / Kotlin • Crow's Foot Notation", fill=(148, 163, 184), font=font_subtitle, anchor="mt")
    draw.text((800, 84), "Authors: Roman Tissera (RomanHT) & Kristen Ekedal (KEKEdal) • Path B (3 Entities, 1:0..* Relationships)", fill=(217, 119, 6), font=font_body_bold, anchor="mt")

    # Connectors
    # 1. USER_PROFILE -> ALERT (owns)
    draw.line([(410, 230), (960, 230)], fill=(56, 189, 248), width=3)
    draw.text((685, 214), "owns (1 : 0..*)", fill=(125, 211, 252), font=font_body_bold, anchor="mm")

    # 2. ALERT -> SIGHTING (tracks)
    draw.line([(1140, 520), (1140, 680), (960, 680)], fill=(45, 212, 191), width=3)
    draw.text((1050, 662), "tracks (1 : 0..*)", fill=(94, 234, 212), font=font_body_bold, anchor="mm")

    # 3. USER_PROFILE -> SIGHTING (spots)
    draw.line([(410, 320), (470, 320), (470, 680), (540, 680)], fill=(56, 189, 248), width=2)
    draw.text((495, 490), "spots (1 : 0..*)", fill=(125, 211, 252), font=font_body_bold, anchor="mm")

    def draw_card(x, y, w, h, header_bg, title, fields):
        draw.rounded_rectangle([x, y, x + w, y + h], radius=8, fill=(15, 23, 42), outline=(51, 65, 85), width=2)
        draw.rounded_rectangle([x, y, x + w, y + 40], radius=8, fill=header_bg)
        draw.rectangle([x, y + 25, x + w, y + 40], fill=header_bg)
        draw.text((x + w // 2, y + 20), title, fill=(255, 255, 255), font=font_header, anchor="mm")

        cur_y = y + 54
        for tag, name, col_type in fields:
            if tag == "PK":
                draw.text((x + 10, cur_y), tag, fill=(56, 189, 248), font=font_body_bold)
            elif tag.startswith("UQ"):
                draw.text((x + 10, cur_y), tag, fill=(245, 158, 11), font=font_body_bold)
            elif tag.startswith("FK"):
                draw.text((x + 10, cur_y), tag, fill=(236, 72, 153), font=font_body_bold)
            elif tag == "ATT":
                draw.text((x + 10, cur_y), "*", fill=(56, 189, 248), font=font_body_bold)
            else:
                draw.text((x + 10, cur_y), "", fill=(148, 163, 184), font=font_body)

            draw.text((x + 44, cur_y), name, fill=(241, 245, 249), font=font_body_bold if tag else font_body)
            draw.text((x + w - 12, cur_y), col_type, fill=(148, 163, 184), font=font_body, anchor="ra")
            cur_y += 22

    # 1. USER_PROFILE
    user_fields = [
        ("PK", "user_profile_id", "BIGINT IDENTITY"),
        ("UQ1", "external_key", "UUID NOT NULL"),
        ("UQ2", "oauth_key", "VARCHAR(255) NN"),
        ("UQ3", "email", "VARCHAR(255) NN"),
        ("", "display_name", "VARCHAR(100) NN"),
        ("", "avatar_url", "VARCHAR(1024) NULL"),
        ("", "phone_number", "VARCHAR(30) NULL"),
        ("", "latitude / longitude", "DOUBLE (Non-UQ)"),
        ("", "created", "TIMESTAMPTZ NN")
    ]
    draw_card(60, 130, 350, 270, (30, 58, 138), "USER_PROFILE (user_profile)", user_fields)

    # 2. ALERT
    alert_fields = [
        ("PK", "alert_id", "BIGINT IDENTITY"),
        ("UQ1", "external_key", "UUID NOT NULL"),
        ("FK1", "owner_id", "BIGINT (CASCADE)"),
        ("", "pet_name", "VARCHAR(100) NN"),
        ("", "species / breed", "VARCHAR(50)/(100)"),
        ("", "color_markings", "VARCHAR(255) NN"),
        ("", "collar_description", "VARCHAR(255) NULL"),
        ("", "is_microchipped", "BOOLEAN NN"),
        ("ATT", "photo_url (Cloud)", "VARCHAR(1024) NULL"),
        ("", "last_seen_timestamp", "TIMESTAMPTZ NN"),
        ("", "last_seen_lat / lng", "DOUBLE PRECISION"),
        ("", "last_seen_address", "VARCHAR(255) NULL"),
        ("", "status (Enum)", "ACTIVE|REUNITED|CLOSED"),
        ("", "resolution_notes", "TEXT NULL"),
        ("", "created / updated", "TIMESTAMPTZ NN")
    ]
    draw_card(960, 130, 380, 390, (180, 83, 9), "ALERT (alert)", alert_fields)

    # 3. SIGHTING
    sighting_fields = [
        ("PK", "sighting_id", "BIGINT IDENTITY"),
        ("UQ1", "external_key", "UUID NOT NULL"),
        ("FK1", "alert_id", "BIGINT (CASCADE)"),
        ("FK2", "spotter_id", "BIGINT (RESTRICT)"),
        ("ATT", "photo_url (Evidence)", "VARCHAR(1024) NULL"),
        ("", "sighting_timestamp", "TIMESTAMPTZ NN"),
        ("", "latitude / longitude", "DOUBLE PRECISION"),
        ("", "location_description", "VARCHAR(255) NULL"),
        ("", "direction (Enum)", "COMPASS 8-WAY"),
        ("", "direction_notes", "VARCHAR(255) NULL"),
        ("", "notes / created", "TEXT, TIMESTAMPTZ")
    ]
    draw_card(540, 520, 420, 310, (15, 118, 110), "SIGHTING (sighting)", sighting_fields)

    # ==================== LEGEND / NOTATION KEY ====================
    draw.rounded_rectangle([60, 450, 460, 860], radius=8, fill=(30, 41, 59), outline=(71, 85, 105), width=1)
    draw.text((80, 465), "RELATIONAL ARCHITECTURE & NOTATION KEY", fill=(248, 250, 252), font=font_body_bold)
    draw.line([(80, 483), (440, 483)], fill=(71, 85, 105), width=1)

    draw.text((80, 495), "PK", fill=(56, 189, 248), font=font_body_bold)
    draw.text((115, 495), "Primary Key (Surrogate BIGINT - un-numbered)", fill=(203, 213, 225), font=font_body)

    draw.text((80, 517), "UQ1", fill=(245, 158, 11), font=font_body_bold)
    draw.text((115, 517), "Unique Key 1 (Public UUID external_key)", fill=(203, 213, 225), font=font_body)

    draw.text((80, 539), "UQ2", fill=(245, 158, 11), font=font_body_bold)
    draw.text((115, 539), "Unique Key 2 (OAuth Google subject key)", fill=(203, 213, 225), font=font_body)

    draw.text((80, 561), "UQ3", fill=(245, 158, 11), font=font_body_bold)
    draw.text((115, 561), "Unique Key 3 (Verified account email)", fill=(203, 213, 225), font=font_body)

    draw.text((80, 583), "FK1", fill=(236, 72, 153), font=font_body_bold)
    draw.text((115, 583), "Foreign Key 1 (owner_id, alert_id)", fill=(203, 213, 225), font=font_body)

    draw.text((80, 605), "FK2", fill=(236, 72, 153), font=font_body_bold)
    draw.text((115, 605), "Foreign Key 2 (spotter_id -> user_profile)", fill=(203, 213, 225), font=font_body)

    draw.line([(80, 627), (440, 627)], fill=(51, 65, 85), width=1)

    draw.text((80, 639), "Crow's Foot: ||--o{ = One to Zero-or-More (3NF)", fill=(148, 163, 184), font=font_small)
    draw.text((80, 659), "Option A: Direct Cloud Photo URLs on Alert & Sighting", fill=(148, 163, 184), font=font_small)
    draw.text((80, 679), "Entities: 3 Production JPA Classes (Idiomatic Kotlin)", fill=(148, 163, 184), font=font_small)
    draw.text((80, 699), "Target DB: PostgreSQL 16+ (H2 in Postgres mode)", fill=(56, 189, 248), font=font_small)
    draw.text((80, 719), "Branching: Hierarchical Slashes (feature/entities)", fill=(245, 158, 11), font=font_small)

    draw.rounded_rectangle([75, 742, 445, 845], radius=6, fill=(15, 23, 42))
    draw.text((85, 754), "Path B Architecture Highlights:", fill=(56, 189, 248), font=font_body_bold)
    draw.text((85, 774), "• Zero many-to-many tables (pure 1:0..* hierarchy)", fill=(203, 213, 225), font=font_small)
    draw.text((85, 792), "• User latitude/longitude stored non-uniquely", fill=(203, 213, 225), font=font_small)
    draw.text((85, 810), "• Alert holds pet traits + initial last_seen_* data", fill=(203, 213, 225), font=font_small)
    draw.text((85, 828), "• PK un-numbered; FK1/FK2 & UQ1/UQ2/UQ3 numbered", fill=(203, 213, 225), font=font_small)

    out_path = r"C:\Users\Tisse\deep-dive\java-kotlin\projects\pet-amber\docs\img\erd.png"
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    img.save(out_path, "PNG")
    print(f"Generated {out_path}")

if __name__ == "__main__":
    generate_png()
