import os
import json
import re
from datetime import datetime
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.pdfgen import canvas
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, KeepTogether, HRFlowable, Preformatted
)
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle

class NumberedCanvas(canvas.Canvas):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        num_pages = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self.draw_page_decorations(num_pages)
            super().showPage()
        super().save()

    def draw_page_decorations(self, page_count):
        self.saveState()
        self.setFont("Helvetica-Bold", 8)
        self.setFillColor(colors.HexColor("#475569"))

        # Running Header on page 2+
        if self._pageNumber > 1:
            self.drawString(36, 764, "PET AMBER · COMPLETE CONVERSATION TRANSCRIPT ARCHIVE")
            self.drawRightString(612 - 36, 764, "ROMAN TISSERA · CAPSTONE PROJECT")
            self.setStrokeColor(colors.HexColor("#CBD5E1"))
            self.setLineWidth(0.6)
            self.line(36, 758, 612 - 36, 758)

        # Running Footer on all pages
        self.setFont("Helvetica", 7.5)
        self.drawString(36, 18, "Antigravity AI Session 5f6f41ff · Deep Dive Coding · CNM Ingenuity")
        page_str = f"Page {self._pageNumber} of {page_count}"
        self.drawRightString(612 - 36, 18, page_str)
        self.setStrokeColor(colors.HexColor("#CBD5E1"))
        self.setLineWidth(0.6)
        self.line(36, 26, 612 - 36, 26)
        self.restoreState()

def clean_markdown_to_xml(text):
    """Safely escapes text and transforms markdown formatting into ReportLab Paragraph XML."""
    if not text:
        return ""
    
    # 1. Escape XML essentials first
    text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    
    # 2. Convert Bold: **text** -> <b>text</b>
    text = re.sub(r'\*\*(.+?)\*\*', r'<b>\1</b>', text)
    
    # 3. Convert Italic: *text* -> <i>text</i>
    text = re.sub(r'(?<!\*)\*([^*]+?)\*(?!\*)', r'<i>\1</i>', text)
    
    # 4. Convert Inline Code: `text` -> colorized bold
    text = re.sub(r'`([^`]+?)`', r'<font color="#0284C7"><b>\1</b></font>', text)
    
    # 5. Convert Markdown links [label](url) -> underlined text
    text = re.sub(r'\[([^\]]+)\]\(([^)]+)\)', r'<font color="#2563EB"><u>\1</u></font>', text)
    
    return text

def safe_paragraph(text, style):
    """Guarantees crash-proof paragraph rendering with graceful plain-text fallback."""
    if not text:
        return Paragraph("", style)
    try:
        xml_text = clean_markdown_to_xml(text)
        return Paragraph(xml_text, style)
    except Exception:
        plain_text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        return Paragraph(plain_text, style)

def wrap_code_lines(code_text, max_len=82):
    """Wraps long lines in code blocks so they do not clip margins."""
    wrapped_lines = []
    for line in code_text.split('\n'):
        if not line:
            wrapped_lines.append("")
            continue
        while len(line) > max_len:
            wrapped_lines.append(line[:max_len])
            line = "    " + line[max_len:]
        wrapped_lines.append(line)
    return '\n'.join(wrapped_lines)

def parse_transcript(transcript_path):
    """Parses transcript_full.jsonl into ordered turns."""
    turns = []
    if not os.path.exists(transcript_path):
        return turns

    with open(transcript_path, 'r', encoding='utf-8') as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            data = json.loads(line)
            t = data.get('type')
            ts = data.get('created_at', '')
            
            if t == 'USER_INPUT':
                content = data.get('content', '')
                turns.append(('USER', content, ts))
            elif t == 'PLANNER_RESPONSE':
                content = data.get('content', '')
                if content:
                    turns.append(('NOVA', content, ts))
    return turns

def build_conversation_pdf(output_pdf_path, transcript_path):
    os.makedirs(os.path.dirname(output_pdf_path), exist_ok=True)
    doc = SimpleDocTemplate(
        output_pdf_path,
        pagesize=letter,
        leftMargin=36,
        rightMargin=36,
        topMargin=32,
        bottomMargin=32
    )

    styles = getSampleStyleSheet()

    # Base Colors
    c_primary = colors.HexColor("#0F172A")
    c_user_header = colors.HexColor("#1E3A8A")
    c_nova_header = colors.HexColor("#D97706")
    c_user_bg = colors.HexColor("#EFF6FF")
    c_code_bg = colors.HexColor("#0F172A")

    # Typography Styles
    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=14,
        leading=17,
        textColor=colors.white
    )
    meta_style = ParagraphStyle(
        'MetaRight',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8,
        leading=11,
        textColor=colors.white,
        alignment=2
    )
    h1_style = ParagraphStyle(
        'SectionH1',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=10.5,
        leading=13.5,
        textColor=c_user_header,
        spaceBefore=6,
        spaceAfter=3,
        keepWithNext=True
    )
    h2_style = ParagraphStyle(
        'SectionH2',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=9.5,
        leading=12,
        textColor=colors.HexColor("#1E293B"),
        spaceBefore=5,
        spaceAfter=2,
        keepWithNext=True
    )
    h3_style = ParagraphStyle(
        'SectionH3',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=8.5,
        leading=11,
        textColor=colors.HexColor("#334155"),
        spaceBefore=4,
        spaceAfter=2,
        keepWithNext=True
    )
    body_style = ParagraphStyle(
        'BodyCustom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8,
        leading=10.5,
        textColor=c_primary,
        spaceAfter=2
    )
    user_body_style = ParagraphStyle(
        'UserBodyCustom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8,
        leading=10.5,
        textColor=colors.HexColor("#1E3A8A"),
        leftIndent=8,
        spaceAfter=2
    )
    bullet_style = ParagraphStyle(
        'BulletCustom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8,
        leading=10.5,
        textColor=c_primary,
        leftIndent=12,
        firstLineIndent=-8,
        spaceAfter=2
    )
    code_style = ParagraphStyle(
        'CodeText',
        parent=styles['Normal'],
        fontName='Courier',
        fontSize=6.2,
        leading=7.8,
        textColor=colors.HexColor("#38BDF8")
    )
    turn_hdr_user = ParagraphStyle(
        'TurnHdrU',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=8.5,
        leading=11,
        textColor=colors.white
    )
    turn_hdr_nova = ParagraphStyle(
        'TurnHdrN',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=8.5,
        leading=11,
        textColor=colors.white
    )
    summary_box_style = ParagraphStyle(
        'SummaryBox',
        parent=styles['Normal'],
        fontName='Helvetica-Oblique',
        fontSize=7,
        leading=8.8,
        textColor=colors.HexColor("#475569")
    )

    story = []

    # ==================== COVER & OVERVIEW HEADER ====================
    banner_left = Paragraph("<b>PET AMBER · COMPLETE CONVERSATION ARCHIVE</b><br/><font size=8.5><b>Full End-to-End Development Trajectory &amp; Technical Dialogue</b></font><br/>Transfer &amp; Audit Document for Gemini &amp; Deep Dive Capstone", title_style)
    banner_right = Paragraph("<b>Student:</b> Roman Tissera (RomanHT)<br/><b>Teammate:</b> Kristen Ekedal<br/><b>Date:</b> October 27 – November 30, 2026<br/><b>Turns:</b> 86 Dialogue Exchanged", meta_style)
    banner_tbl = Table([[banner_left, banner_right]], colWidths=[350, 190])
    banner_tbl.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), c_user_header),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
        ('TOPPADDING', (0,0), (-1,-1), 6),
        ('BOTTOMPADDING', (0,0), (-1,-1), 6),
        ('LEFTPADDING', (0,0), (-1,-1), 8),
        ('RIGHTPADDING', (0,0), (-1,-1), 8),
    ]))
    story.append(banner_tbl)
    story.append(Spacer(1, 5))

    # Executive Summary Card
    exec_summary_p = Paragraph(
        "<b>Executive Context &amp; Purpose:</b> This document contains the complete chronological dialogue record of the Pet Amber Capstone project between Roman Tissera and Nova (Antigravity AI Tech Lead &amp; Orchestrator). It covers the full arc: problem ideation, requirements definition, relational database architecture (Crow's Foot 3NF ERD, numbered keys `FK1/FK2/UQ1/UQ2/UQ3`, un-numbered `PK`), Spring Data JPA Kotlin entity construction (`UserProfile`, `PetId`, `IncidentReport`, `Squad`, `Sighting`), package refactoring, unit tests, and Git branch governance (`feature/entities`). This PDF is formatted for direct transfer to Gemini for contextual review, grading, or continued AI-assisted development.",
        body_style
    )
    exec_tbl = Table([[exec_summary_p]], colWidths=[540])
    exec_tbl.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#F1F5F9")),
        ('BOX', (0,0), (-1,-1), 0.75, colors.HexColor("#94A3B8")),
        ('TOPPADDING', (0,0), (-1,-1), 4),
        ('BOTTOMPADDING', (0,0), (-1,-1), 4),
        ('LEFTPADDING', (0,0), (-1,-1), 8),
        ('RIGHTPADDING', (0,0), (-1,-1), 8),
    ]))
    story.append(exec_tbl)
    story.append(Spacer(1, 6))

    # Project Specifications Matrix
    spec_data = [
        [Paragraph("<b>Component</b>", ParagraphStyle('SH', fontName='Helvetica-Bold', fontSize=7.5, textColor=colors.white)),
         Paragraph("<b>Details &amp; Current State</b>", ParagraphStyle('SD', fontName='Helvetica-Bold', fontSize=7.5, textColor=colors.white))],
        [Paragraph("<b>Target Domain</b>", body_style), Paragraph("Community Lost &amp; Found Pet Alert &amp; Volunteer Search Squad Coordination", body_style)],
        [Paragraph("<b>Database &amp; ERD</b>", body_style), Paragraph("PostgreSQL 3NF (5 Normalized Entities: `user_profile`, `pet_id`, `incident_report`, `squad`, `sighting`)", body_style)],
        [Paragraph("<b>Key Notation Rules</b>", body_style), Paragraph("PK strictly un-numbered. FK1, FK2, UQ1, UQ2, UQ3 explicitly numbered on own rows. Zero `#` signs.", body_style)],
        [Paragraph("<b>Media Strategy</b>", body_style), Paragraph("Option A: Direct Cloud Photo URLs on `pet_id` (avatar) and `sighting` (evidence)", body_style)],
        [Paragraph("<b>Backend Stack</b>", body_style), Paragraph("Spring Boot 3.x, Spring Data JPA, Hibernate, 100% Idiomatic Kotlin", body_style)],
        [Paragraph("<b>Active Git Branch</b>", body_style), Paragraph("`feature/entities` (Hierarchical slashes only, zero spinal hyphens per instructor Nick Bennett)", body_style)],
        [Paragraph("<b>Local Deliverables</b>", body_style), Paragraph("`C:\\Users\\Tisse\\Downloads\\Pet Amber` (PDF, SVG, PNG, DDL, 5 Entity `.kt` files)", body_style)]
    ]
    spec_tbl = Table(spec_data, colWidths=[130, 410])
    spec_tbl.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), c_user_header),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor("#CBD5E1")),
        ('TOPPADDING', (0,0), (-1,-1), 2),
        ('BOTTOMPADDING', (0,0), (-1,-1), 2),
        ('LEFTPADDING', (0,0), (-1,-1), 5),
        ('RIGHTPADDING', (0,0), (-1,-1), 5),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor("#F8FAFC")])
    ]))
    story.append(spec_tbl)
    story.append(Spacer(1, 8))

    story.append(HRFlowable(width="100%", thickness=1, color=colors.HexColor("#CBD5E1"), spaceBefore=2, spaceAfter=6))
    story.append(Paragraph("<b>CHRONOLOGICAL CONVERSATION DIALOGUE TRANSCRIPT (TURNS 1 – 86)</b>", h1_style))
    story.append(Spacer(1, 4))

    # ==================== PARSE AND RENDER TURNS ====================
    turns = parse_transcript(transcript_path)

    for idx, (role, content, ts) in enumerate(turns):
        turn_num = idx + 1
        
        # Clean timestamp display
        ts_display = ""
        if ts:
            try:
                dt = datetime.fromisoformat(ts.replace("Z", "+00:00"))
                ts_display = dt.strftime("%b %d, %Y · %I:%M %p")
            except:
                ts_display = ts[:19]

        if role == 'USER':
            has_summary = "<CONTEXT_SUMMARY>" in content
            summary_content = ""
            if has_summary:
                m_sum = re.search(r'<CONTEXT_SUMMARY>(.*?)</CONTEXT_SUMMARY>', content, re.DOTALL)
                if m_sum:
                    summary_content = m_sum.group(1).strip()
            
            # Extract user request body
            m_req = re.search(r'<USER_REQUEST>(.*?)</USER_REQUEST>', content, re.DOTALL)
            if m_req:
                user_msg = m_req.group(1).strip()
            else:
                user_msg = re.sub(r'<CONTEXT_SUMMARY>.*?</CONTEXT_SUMMARY>', '', content, flags=re.DOTALL)
                user_msg = re.sub(r'<ADDITIONAL_METADATA>.*?</ADDITIONAL_METADATA>', '', user_msg, flags=re.DOTALL).strip()

            # Extract image attachments
            attachments = re.findall(r'media_\d+_[a-f0-9]+\.(?:png|jpg|jpeg)', content)
            
            # User Header Table
            hdr_left = Paragraph(f"<b>TURN {turn_num} · 👤 USER (Roman Tissera)</b>", turn_hdr_user)
            hdr_right = Paragraph(f"<font size=7>{ts_display}</font>", ParagraphStyle('HdrRU', fontName='Helvetica', fontSize=7, textColor=colors.white, alignment=2))
            hdr_tbl = Table([[hdr_left, hdr_right]], colWidths=[380, 160])
            hdr_tbl.setStyle(TableStyle([
                ('BACKGROUND', (0,0), (-1,-1), c_user_header),
                ('TOPPADDING', (0,0), (-1,-1), 2),
                ('BOTTOMPADDING', (0,0), (-1,-1), 2),
                ('LEFTPADDING', (0,0), (-1,-1), 6),
                ('RIGHTPADDING', (0,0), (-1,-1), 6),
            ]))
            story.append(hdr_tbl)
            story.append(Spacer(1, 2))

            # If there was a compaction summary in this prompt
            if summary_content:
                clean_sum = summary_content[:800].replace('\n', '<br/>')
                sum_p = safe_paragraph(f"<b>[Session Compaction Checkpoint Summary]:</b><br/>{clean_sum}...", summary_box_style)
                sum_tbl = Table([[sum_p]], colWidths=[540])
                sum_tbl.setStyle(TableStyle([
                    ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#F1F5F9")),
                    ('BOX', (0,0), (-1,-1), 0.5, colors.HexColor("#94A3B8")),
                    ('TOPPADDING', (0,0), (-1,-1), 3),
                    ('BOTTOMPADDING', (0,0), (-1,-1), 3),
                    ('LEFTPADDING', (0,0), (-1,-1), 6),
                    ('RIGHTPADDING', (0,0), (-1,-1), 6),
                ]))
                story.append(sum_tbl)
                story.append(Spacer(1, 2))

            # Render User paragraphs safely
            for uline in user_msg.split('\n'):
                suline = uline.strip()
                if suline:
                    story.append(safe_paragraph(suline, user_body_style))

            if attachments:
                att_text = f"📎 <b>Attached Image(s):</b> {', '.join(set(attachments))}"
                att_p = Paragraph(att_text, ParagraphStyle('AttP', fontName='Helvetica-Bold', fontSize=7.2, textColor=colors.HexColor("#1E3A8A"), leftIndent=8, spaceBefore=2))
                story.append(att_p)

            story.append(Spacer(1, 6))

        else: # NOVA ASSISTANT
            # Nova Header Table
            hdr_left = Paragraph(f"<b>TURN {turn_num} · 🤖 NOVA (Antigravity Tech Lead &amp; Orchestrator)</b>", turn_hdr_nova)
            hdr_right = Paragraph(f"<font size=7>{ts_display}</font>", ParagraphStyle('HdrRN', fontName='Helvetica', fontSize=7, textColor=colors.white, alignment=2))
            hdr_tbl = Table([[hdr_left, hdr_right]], colWidths=[380, 160])
            hdr_tbl.setStyle(TableStyle([
                ('BACKGROUND', (0,0), (-1,-1), c_nova_header),
                ('TOPPADDING', (0,0), (-1,-1), 2),
                ('BOTTOMPADDING', (0,0), (-1,-1), 2),
                ('LEFTPADDING', (0,0), (-1,-1), 6),
                ('RIGHTPADDING', (0,0), (-1,-1), 6),
            ]))
            story.append(hdr_tbl)
            story.append(Spacer(1, 2))

            # Process markdown lines in Nova response
            raw_lines = content.split('\n')
            in_code_block = False
            code_buffer = []

            for line in raw_lines:
                sline = line.strip()

                # Handle Code Blocks
                if sline.startswith("```"):
                    if in_code_block:
                        # Close code block
                        in_code_block = False
                        code_text = "\n".join(code_buffer)
                        
                        # Chunk code into at most 25 lines per table to allow clean multi-page flow
                        clines = code_text.split('\n')
                        chunk_size = 25
                        for c_i in range(0, len(clines), chunk_size):
                            chunk = '\n'.join(clines[c_i:c_i + chunk_size])
                            wrapped_code = wrap_code_lines(chunk)
                            escaped_code = wrapped_code.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
                            pre_block = Preformatted(escaped_code, code_style)
                            code_tbl = Table([[pre_block]], colWidths=[530])
                            code_tbl.setStyle(TableStyle([
                                ('BACKGROUND', (0,0), (-1,-1), c_code_bg),
                                ('BOX', (0,0), (-1,-1), 0.5, colors.HexColor("#334155")),
                                ('TOPPADDING', (0,0), (-1,-1), 3),
                                ('BOTTOMPADDING', (0,0), (-1,-1), 3),
                                ('LEFTPADDING', (0,0), (-1,-1), 6),
                                ('RIGHTPADDING', (0,0), (-1,-1), 6),
                            ]))
                            story.append(code_tbl)
                            story.append(Spacer(1, 1.5))
                        code_buffer = []
                    else:
                        in_code_block = True
                        code_buffer = []
                    continue

                if in_code_block:
                    code_buffer.append(line)
                    continue

                # Headings
                if sline.startswith("### "):
                    story.append(safe_paragraph(sline[4:], h3_style))
                elif sline.startswith("## "):
                    story.append(safe_paragraph(sline[3:], h2_style))
                elif sline.startswith("# "):
                    story.append(safe_paragraph(sline[2:], h1_style))
                elif sline.startswith("---") or sline.startswith("***"):
                    story.append(HRFlowable(width="100%", thickness=0.5, color=colors.HexColor("#E2E8F0"), spaceBefore=2, spaceAfter=2))
                elif sline.startswith("* ") or sline.startswith("- "):
                    bullet_text = "• " + sline[2:]
                    story.append(safe_paragraph(bullet_text, bullet_style))
                elif re.match(r'^\d+\.\s+', sline):
                    m = re.match(r'^(\d+\.\s+)(.*)', sline)
                    num_text = f"<b>{m.group(1)}</b>" + m.group(2)
                    story.append(safe_paragraph(num_text, bullet_style))
                elif sline:
                    story.append(safe_paragraph(sline, body_style))
                else:
                    story.append(Spacer(1, 2))

            # Flush unclosed code block if any
            if in_code_block and code_buffer:
                code_text = "\n".join(code_buffer)
                clines = code_text.split('\n')
                chunk_size = 25
                for c_i in range(0, len(clines), chunk_size):
                    chunk = '\n'.join(clines[c_i:c_i + chunk_size])
                    wrapped_code = wrap_code_lines(chunk)
                    escaped_code = wrapped_code.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
                    pre_block = Preformatted(escaped_code, code_style)
                    code_tbl = Table([[pre_block]], colWidths=[530])
                    code_tbl.setStyle(TableStyle([
                        ('BACKGROUND', (0,0), (-1,-1), c_code_bg),
                        ('BOX', (0,0), (-1,-1), 0.5, colors.HexColor("#334155")),
                        ('TOPPADDING', (0,0), (-1,-1), 3),
                        ('BOTTOMPADDING', (0,0), (-1,-1), 3),
                        ('LEFTPADDING', (0,0), (-1,-1), 6),
                        ('RIGHTPADDING', (0,0), (-1,-1), 6),
                    ]))
                    story.append(code_tbl)
                    story.append(Spacer(1, 1.5))

            story.append(Spacer(1, 5))

    doc.build(story, canvasmaker=NumberedCanvas)
    print(f"Successfully generated PDF: {output_pdf_path}")

if __name__ == "__main__":
    t_path = r"C:\Users\Tisse\.gemini\antigravity\brain\5f6f41ff-2fd8-46e4-af35-251d9f544308\.system_generated\logs\transcript_full.jsonl"
    out_path = r"C:\Users\Tisse\Downloads\Pet Amber\Pet_Amber_Full_Conversation_Transcript.pdf"
    build_conversation_pdf(out_path, t_path)
