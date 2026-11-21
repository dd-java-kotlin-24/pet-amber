import os
from PIL import Image, ImageDraw, ImageFont

def generate_png():
    width = 1600
    height = 1040
    img = Image.new("RGBA", (width, height), (11, 17, 32, 255))
    draw = ImageDraw.Draw(img)

    try:
        font_title = ImageFont.truetype("arial.ttf", 26)
        font_subtitle = ImageFont.truetype("arial.ttf", 13)
        font_header = ImageFont.truetype("arialbd.ttf", 14)
        font_body_bold = ImageFont.truetype("arialbd.ttf", 11)
        font_body = ImageFont.truetype("arial.ttf", 11)
        font_small = ImageFont.truetype("arial.ttf", 10)
    except:
        font_title = font_subtitle = font_header = font_body_bold = font_body = font_small = ImageFont.load_default()

    # Draw Title & Subtitle
    draw.text((800, 30), "PET AMBER · SERVER ENTITY-RELATIONSHIP DIAGRAM (ERD)", fill=(248, 250, 252), font=font_title, anchor="mt")
    draw.text((800, 64), "PostgreSQL 3NF Relational Architecture • Spring Data JPA / Kotlin • Crow's Foot Notation", fill=(148, 163, 184), font=font_subtitle, anchor="mt")
    draw.text((800, 86), "Authors: Roman Tissera (RomanHT) & Kristen Ekedal (KEKEdal) • Numbered Key Notation (FK1, FK2, UQ1..)", fill=(217, 119, 6), font=font_body_bold, anchor="mt")

    # Connectors
    # 1. User -> Pet_Id
    draw.line([(370, 230), (480, 230)], fill=(56, 189, 248), width=3)
    draw.text((425, 215), "owns (1 : 0..*)", fill=(125, 211, 252), font=font_body_bold, anchor="mm")

    # 2. Pet_Id -> Incident_Report
    draw.line([(810, 230), (930, 230)], fill=(52, 211, 153), width=3)
    draw.text((870, 215), "involves (1 : 0..*)", fill=(110, 231, 183), font=font_body_bold, anchor="mm")

    # 3. User -> Squad
    draw.line([(370, 340), (430, 340), (430, 640), (480, 640)], fill=(129, 140, 248), width=2)
    draw.text((410, 480), "joins (1 : 0..*)", fill=(165, 180, 252), font=font_body_bold, anchor="mm")

    # 4. Incident_Report -> Squad
    draw.line([(930, 460), (860, 460), (860, 640), (810, 640)], fill=(245, 158, 11), width=2)
    draw.text((885, 550), "mobilizes", fill=(252, 211, 77), font=font_body_bold, anchor="mm")

    # 5. Incident_Report -> Sighting
    draw.line([(1100, 520), (1100, 570)], fill=(45, 212, 191), width=3)
    draw.text((1145, 545), "tracks", fill=(94, 234, 212), font=font_body_bold, anchor="mm")

    # 6. User -> Sighting (spots)
    draw.line([(370, 290), (450, 290), (450, 830), (930, 830)], fill=(56, 189, 248), width=2)
    draw.text((690, 815), "spots (1 : 0..*)", fill=(125, 211, 252), font=font_body_bold, anchor="mm")

    # Helper function to draw an entity card
    def draw_card(x, y, w, h, header_bg, title, fields):
        draw.rounded_rectangle([x, y, x + w, y + h], radius=8, fill=(15, 23, 42), outline=(51, 65, 85), width=2)
        draw.rounded_rectangle([x, y, x + w, y + 40], radius=8, fill=header_bg)
        draw.rectangle([x, y + 25, x + w, y + 40], fill=header_bg)
        draw.text((x + w // 2, y + 20), title, fill=(255, 255, 255), font=font_header, anchor="mm")

        cur_y = y + 55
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

            draw.text((x + 42, cur_y), name, fill=(241, 245, 249), font=font_body_bold if tag else font_body)
            draw.text((x + w - 12, cur_y), col_type, fill=(148, 163, 184), font=font_body, anchor="ra")
            cur_y += 22

    # 1. USER_PROFILE
    user_fields = [
        ("PK", "user_profile_id", "BIGINT IDENTITY"),
        ("UQ1", "external_key", "UUID NOT NULL"),
        ("UQ2", "oauth_key", "VARCHAR(255) NN"),
        ("UQ3", "email", "VARCHAR(255) NN"),
        ("", "display_name", "VARCHAR(100) NN"),
        ("", "avatar_url", "VARCHAR(1024)"),
        ("", "phone_number", "VARCHAR(30)"),
        ("", "created", "TIMESTAMPTZ NN")
    ]
    draw_card(50, 130, 320, 260, (30, 58, 138), "USER_PROFILE (user_profile)", user_fields)

    # 2. PET_ID
    pet_fields = [
        ("PK", "pet_id", "BIGINT IDENTITY"),
        ("UQ1", "external_key", "UUID NOT NULL"),
        ("FK1", "owner_id", "BIGINT (CASCADE)"),
        ("", "pet_name", "VARCHAR(100) NN"),
        ("", "species / breed", "VARCHAR(50)/(100)"),
        ("", "color_markings", "VARCHAR(255) NN"),
        ("", "collar_description", "VARCHAR(255)"),
        ("", "is_microchipped", "BOOLEAN NN"),
        ("ATT", "photo_url (Cloud)", "VARCHAR(1024)"),
        ("", "created / updated", "TIMESTAMPTZ NN")
    ]
    draw_card(480, 130, 330, 320, (4, 120, 87), "PET_ID (pet_id)", pet_fields)

    # 3. INCIDENT_REPORT
    incident_fields = [
        ("PK", "incident_report_id", "BIGINT IDENTITY"),
        ("UQ1", "external_key", "UUID NOT NULL"),
        ("FK1", "pet_id", "BIGINT (CASCADE)"),
        ("", "pet_name (Copy)", "VARCHAR(100) NN"),
        ("", "last_seen_timestamp", "TIMESTAMPTZ NN"),
        ("", "last_seen_coords", "DOUBLE PRECISION"),
        ("", "last_seen_address", "VARCHAR(255)"),
        ("", "status (Enum)", "ACTIVE|REUNITED"),
        ("", "resolution_notes", "TEXT NULL"),
        ("", "created / updated", "TIMESTAMPTZ NN")
    ]
    draw_card(930, 130, 340, 330, (180, 83, 9), "INCIDENT_REPORT (incident_report)", incident_fields)

    # 4. SQUAD
    squad_fields = [
        ("PK", "squad_id", "BIGINT IDENTITY"),
        ("FK1", "user_id", "BIGINT UQ1 (CASCADE)"),
        ("FK2", "incident_report_id", "BIGINT UQ1 (CASCADE)"),
        ("", "joined / is_active", "TIMESTAMPTZ, BOOL")
    ]
    draw_card(480, 550, 330, 150, (67, 56, 202), "SQUAD (squad)", squad_fields)

    # 5. SIGHTING
    sighting_fields = [
        ("PK", "sighting_id", "BIGINT IDENTITY"),
        ("UQ1", "external_key", "UUID NOT NULL"),
        ("FK1", "incident_report_id", "BIGINT (CASCADE)"),
        ("FK2", "spotter_id", "BIGINT (RESTRICT)"),
        ("ATT", "photo_url (Evidence)", "VARCHAR(1024)"),
        ("", "sighting_timestamp", "TIMESTAMPTZ NN"),
        ("", "latitude, longitude", "DOUBLE PRECISION"),
        ("", "direction (Enum)", "COMPASS 8-WAY"),
        ("", "direction_notes", "VARCHAR(255)"),
        ("", "notes / created", "TEXT, TIMESTAMPTZ")
    ]
    draw_card(930, 570, 340, 330, (15, 118, 110), "SIGHTING (sighting)", sighting_fields)

    # ==================== LEGEND / NOTATION KEY ====================
    draw.rounded_rectangle([50, 440, 440, 930], radius=8, fill=(30, 41, 59), outline=(71, 85, 105), width=1)
    draw.text((70, 455), "RELATIONAL ARCHITECTURE & NOTATION KEY", fill=(248, 250, 252), font=font_body_bold)
    draw.line([(70, 473), (420, 473)], fill=(71, 85, 105), width=1)

    draw.text((70, 485), "PK", fill=(56, 189, 248), font=font_body_bold)
    draw.text((105, 485), "Primary Key (Surrogate BIGINT - un-numbered)", fill=(203, 213, 225), font=font_body)

    draw.text((70, 507), "FK1", fill=(236, 72, 153), font=font_body_bold)
    draw.text((105, 507), "Foreign Key 1 (Target parent link: owner_id, pet_id)", fill=(203, 213, 225), font=font_body)

    draw.text((70, 529), "FK2", fill=(236, 72, 153), font=font_body_bold)
    draw.text((105, 529), "Foreign Key 2 (Secondary parent link: incident_id, spotter)", fill=(203, 213, 225), font=font_body)

    draw.text((70, 551), "UQ1", fill=(245, 158, 11), font=font_body_bold)
    draw.text((105, 551), "Unique Key 1 (UUID external_key / Composite pair)", fill=(203, 213, 225), font=font_body)

    draw.text((70, 573), "UQ2", fill=(245, 158, 11), font=font_body_bold)
    draw.text((105, 573), "Unique Key 2 (OAuth Google subject identifier)", fill=(203, 213, 225), font=font_body)

    draw.text((70, 595), "UQ3", fill=(245, 158, 11), font=font_body_bold)
    draw.text((105, 595), "Unique Key 3 (Unique account email address)", fill=(203, 213, 225), font=font_body)

    draw.line([(70, 615), (420, 615)], fill=(51, 65, 85), width=1)

    draw.text((70, 625), "Crow's Foot: ||--o{ = One to Zero-or-More (Strict 3NF)", fill=(148, 163, 184), font=font_small)
    draw.text((70, 645), "Option A: Direct Cloud Photo URLs on PetId & Sighting", fill=(148, 163, 184), font=font_small)
    draw.text((70, 665), "Entities: 5 Production JPA Classes (Idiomatic Kotlin)", fill=(148, 163, 184), font=font_small)
    draw.text((70, 685), "Target DB: PostgreSQL 16+ (H2 in Postgres mode)", fill=(56, 189, 248), font=font_small)
    draw.text((70, 705), "Branching: Hierarchical Slashes (feature/entities)", fill=(245, 158, 11), font=font_small)

    draw.rounded_rectangle([65, 725, 425, 915], radius=6, fill=(15, 23, 42))
    draw.text((75, 740), "Key Architecture Rules:", fill=(56, 189, 248), font=font_body_bold)
    draw.text((75, 762), "• Pet_Id isolates biological pet identity", fill=(203, 213, 225), font=font_small)
    draw.text((75, 782), "• Incident_Report copies pet_name for integrity", fill=(203, 213, 225), font=font_small)
    draw.text((75, 802), "• Squad joins volunteers with composite UQ", fill=(203, 213, 225), font=font_small)
    draw.text((75, 822), "• Sighting tracks direction & evidence photo", fill=(203, 213, 225), font=font_small)
    draw.text((75, 842), "• Corroboration removed per product streamlining", fill=(203, 213, 225), font=font_small)
    draw.text((75, 862), "• Numbered keys: PK unnumbered, FK1/2, UQ1/2/3", fill=(203, 213, 225), font=font_small)
    draw.text((75, 882), "• Git convention: feature/entities (no spinal)", fill=(245, 158, 11), font=font_small)

    out_path = r"C:\Users\Tisse\deep-dive\java-kotlin\projects\pet-amber\docs\img\erd.png"
    img.save(out_path, "PNG")
    print(f"Generated {out_path}")

if __name__ == "__main__":
    generate_png()
