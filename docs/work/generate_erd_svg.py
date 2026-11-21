import os

def generate_svg():
    svg_content = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1600 1020" width="1600" height="1020" style="background:#0b1120; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;">
  <defs>
    <linearGradient id="grad-user" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#1e3a8a"/>
      <stop offset="100%" stop-color="#0284c7"/>
    </linearGradient>
    <linearGradient id="grad-pet" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#047857"/>
      <stop offset="100%" stop-color="#10b981"/>
    </linearGradient>
    <linearGradient id="grad-incident" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#b45309"/>
      <stop offset="100%" stop-color="#f59e0b"/>
    </linearGradient>
    <linearGradient id="grad-squad" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#4338ca"/>
      <stop offset="100%" stop-color="#6366f1"/>
    </linearGradient>
    <linearGradient id="grad-sighting" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#0f766e"/>
      <stop offset="100%" stop-color="#14b8a6"/>
    </linearGradient>
    <filter id="shadow" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="0" dy="6" stdDeviation="8" flood-color="#000000" flood-opacity="0.5"/>
    </filter>
  </defs>

  <!-- Title & Metadata -->
  <text x="800" y="44" text-anchor="middle" font-size="28" font-weight="bold" fill="#f8fafc" letter-spacing="1.5">PET AMBER · SERVER ENTITY-RELATIONSHIP DIAGRAM (ERD)</text>
  <text x="800" y="73" text-anchor="middle" font-size="14" fill="#94a3b8">PostgreSQL 3NF Relational Architecture • Spring Data JPA / Kotlin • Crow's Foot Notation</text>
  <text x="800" y="95" text-anchor="middle" font-size="12" fill="#d97706" font-weight="600">Authors: Roman Tissera (RomanHT) &amp; Kristen Ekedal (KEKEdal) • Numbered Keys (PK, FK1, FK2, UQ1..)</text>

  <!-- Connectors -->
  <!-- 1. USER -> PET_ID (owns) -->
  <path d="M 370 230 L 480 230" stroke="#38bdf8" stroke-width="2.5" fill="none"/>
  <circle cx="370" cy="230" r="4" fill="#38bdf8"/>
  <line x1="380" y1="220" x2="380" y2="240" stroke="#38bdf8" stroke-width="2.5"/>
  <line x1="387" y1="220" x2="387" y2="240" stroke="#38bdf8" stroke-width="2.5"/>
  <circle cx="465" cy="230" r="4" fill="none" stroke="#38bdf8" stroke-width="2"/>
  <line x1="480" y1="230" x2="465" y2="220" stroke="#38bdf8" stroke-width="2.5"/>
  <line x1="480" y1="230" x2="465" y2="240" stroke="#38bdf8" stroke-width="2.5"/>
  <line x1="480" y1="220" x2="480" y2="240" stroke="#38bdf8" stroke-width="2.5"/>
  <text x="425" y="220" text-anchor="middle" font-size="11" fill="#7dd3fc" font-weight="600">owns (1 : 0..*)</text>

  <!-- 2. PET_ID -> INCIDENT_REPORT (involves) -->
  <path d="M 810 230 L 930 230" stroke="#34d399" stroke-width="2.5" fill="none"/>
  <circle cx="810" cy="230" r="4" fill="#34d399"/>
  <line x1="820" y1="220" x2="820" y2="240" stroke="#34d399" stroke-width="2.5"/>
  <line x1="827" y1="220" x2="827" y2="240" stroke="#34d399" stroke-width="2.5"/>
  <circle cx="915" cy="230" r="4" fill="none" stroke="#34d399" stroke-width="2"/>
  <line x1="930" y1="230" x2="915" y2="220" stroke="#34d399" stroke-width="2.5"/>
  <line x1="930" y1="230" x2="915" y2="240" stroke="#34d399" stroke-width="2.5"/>
  <line x1="930" y1="220" x2="930" y2="240" stroke="#34d399" stroke-width="2.5"/>
  <text x="870" y="220" text-anchor="middle" font-size="11" fill="#6ee7b7" font-weight="600">involves (1 : 0..*)</text>

  <!-- 3. USER -> SQUAD (joins) -->
  <path d="M 370 340 L 430 340 L 430 650 L 480 650" stroke="#818cf8" stroke-width="2" fill="none"/>
  <line x1="380" y1="333" x2="380" y2="347" stroke="#818cf8" stroke-width="2"/>
  <line x1="386" y1="333" x2="386" y2="347" stroke="#818cf8" stroke-width="2"/>
  <circle cx="468" cy="650" r="4" fill="none" stroke="#818cf8" stroke-width="2"/>
  <line x1="480" y1="650" x2="468" y2="642" stroke="#818cf8" stroke-width="2"/>
  <line x1="480" y1="650" x2="468" y2="658" stroke="#818cf8" stroke-width="2"/>
  <line x1="480" y1="642" x2="480" y2="658" stroke="#818cf8" stroke-width="2"/>
  <text x="430" y="490" text-anchor="middle" font-size="11" fill="#a5b4fc" font-weight="600" transform="rotate(-90, 430, 490)">joins (1 : 0..*)</text>

  <!-- 4. INCIDENT_REPORT -> SQUAD (mobilizes) -->
  <path d="M 930 460 L 860 460 L 860 650 L 810 650" stroke="#f59e0b" stroke-width="2" fill="none"/>
  <line x1="920" y1="453" x2="920" y2="467" stroke="#f59e0b" stroke-width="2"/>
  <line x1="914" y1="453" x2="914" y2="467" stroke="#f59e0b" stroke-width="2"/>
  <circle cx="822" cy="650" r="4" fill="none" stroke="#f59e0b" stroke-width="2"/>
  <line x1="810" y1="650" x2="822" y2="642" stroke="#f59e0b" stroke-width="2"/>
  <line x1="810" y1="650" x2="822" y2="658" stroke="#f59e0b" stroke-width="2"/>
  <line x1="810" y1="642" x2="810" y2="658" stroke="#f59e0b" stroke-width="2"/>
  <text x="860" y="555" text-anchor="middle" font-size="11" fill="#fcd34d" font-weight="600" transform="rotate(90, 860, 555)">mobilizes (1 : 0..*)</text>

  <!-- 5. INCIDENT_REPORT -> SIGHTING (tracks) -->
  <path d="M 1100 530 L 1100 580" stroke="#2dd4bf" stroke-width="2.5" fill="none"/>
  <line x1="1092" y1="538" x2="1108" y2="538" stroke="#2dd4bf" stroke-width="2"/>
  <line x1="1092" y1="544" x2="1108" y2="544" stroke="#2dd4bf" stroke-width="2"/>
  <circle cx="1100" cy="568" r="4" fill="none" stroke="#2dd4bf" stroke-width="2"/>
  <line x1="1100" y1="580" x2="1092" y2="568" stroke="#2dd4bf" stroke-width="2.5"/>
  <line x1="1100" y1="580" x2="1108" y2="568" stroke="#2dd4bf" stroke-width="2.5"/>
  <line x1="1092" y1="580" x2="1108" y2="580" stroke="#2dd4bf" stroke-width="2.5"/>
  <text x="1135" y="560" text-anchor="start" font-size="11" fill="#5eead4" font-weight="600">tracks (1 : 0..*)</text>

  <!-- 6. USER -> SIGHTING (spots) -->
  <path d="M 370 290 L 450 290 L 450 830 L 930 830" stroke="#38bdf8" stroke-width="2" fill="none"/>
  <line x1="380" y1="283" x2="380" y2="297" stroke="#38bdf8" stroke-width="2"/>
  <line x1="386" y1="283" x2="386" y2="297" stroke="#38bdf8" stroke-width="2"/>
  <circle cx="915" cy="830" r="4" fill="none" stroke="#38bdf8" stroke-width="2"/>
  <line x1="930" y1="830" x2="915" y2="822" stroke="#38bdf8" stroke-width="2"/>
  <line x1="930" y1="830" x2="915" y2="838" stroke="#38bdf8" stroke-width="2"/>
  <line x1="930" y1="822" x2="930" y2="838" stroke="#38bdf8" stroke-width="2"/>
  <text x="690" y="820" text-anchor="middle" font-size="11" fill="#7dd3fc" font-weight="600">spots (1 : 0..*)</text>

  <!-- ================= ENTITY 1: USER_PROFILE ================= -->
  <g transform="translate(50, 140)" filter="url(#shadow)">
    <rect width="320" height="275" rx="8" fill="#1e293b" stroke="#334155" stroke-width="1.5"/>
    <rect width="320" height="38" rx="8" fill="url(#grad-user)"/>
    <rect y="30" width="320" height="8" fill="#0284c7"/>
    <text x="160" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#ffffff" letter-spacing="1">USER_PROFILE</text>

    <!-- Attributes -->
    <rect x="12" y="47" width="26" height="15" rx="3" fill="#0284c7"/>
    <text x="25" y="58" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">PK</text>
    <text x="45" y="59" font-size="12" fill="#f8fafc" font-family="monospace">user_profile_id</text>
    <text x="308" y="59" text-anchor="end" font-size="11" fill="#94a3b8">BIGINT IDENTITY</text>

    <rect x="12" y="70" width="30" height="15" rx="3" fill="#d97706"/>
    <text x="27" y="81" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">UQ1</text>
    <text x="49" y="82" font-size="12" fill="#f8fafc" font-family="monospace">external_key</text>
    <text x="308" y="82" text-anchor="end" font-size="11" fill="#94a3b8">UUID</text>

    <rect x="12" y="93" width="30" height="15" rx="3" fill="#d97706"/>
    <text x="27" y="104" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">UQ2</text>
    <text x="49" y="105" font-size="12" fill="#f8fafc" font-family="monospace">oauth_key</text>
    <text x="308" y="105" text-anchor="end" font-size="11" fill="#94a3b8">VARCHAR(255)</text>

    <rect x="12" y="116" width="30" height="15" rx="3" fill="#d97706"/>
    <text x="27" y="127" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">UQ3</text>
    <text x="49" y="128" font-size="12" fill="#f8fafc" font-family="monospace">email</text>
    <text x="308" y="128" text-anchor="end" font-size="11" fill="#94a3b8">VARCHAR(255)</text>

    <text x="49" y="151" font-size="12" fill="#cbd5e1" font-family="monospace">display_name</text>
    <text x="308" y="151" text-anchor="end" font-size="11" fill="#94a3b8">VARCHAR(100)</text>

    <text x="49" y="174" font-size="12" fill="#94a3b8" font-family="monospace">avatar_url</text>
    <text x="308" y="174" text-anchor="end" font-size="11" fill="#64748b">VARCHAR(1024) NULL</text>

    <text x="49" y="197" font-size="12" fill="#94a3b8" font-family="monospace">phone_number</text>
    <text x="308" y="197" text-anchor="end" font-size="11" fill="#64748b">VARCHAR(30) NULL</text>

    <text x="49" y="220" font-size="12" fill="#cbd5e1" font-family="monospace">created</text>
    <text x="308" y="220" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <rect x="8" y="238" width="304" height="25" rx="4" fill="#0f172a"/>
    <text x="160" y="255" text-anchor="middle" font-size="10" fill="#38bdf8">UQ: external_key, oauth_key, email</text>
  </g>

  <!-- ================= ENTITY 2: PET_ID ================= -->
  <g transform="translate(480, 140)" filter="url(#shadow)">
    <rect width="330" height="360" rx="8" fill="#1e293b" stroke="#334155" stroke-width="1.5"/>
    <rect width="330" height="38" rx="8" fill="url(#grad-pet)"/>
    <rect y="30" width="330" height="8" fill="#10b981"/>
    <text x="165" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#ffffff" letter-spacing="1">PET_ID</text>

    <!-- Attributes -->
    <rect x="12" y="47" width="26" height="15" rx="3" fill="#0284c7"/>
    <text x="25" y="58" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">PK</text>
    <text x="45" y="59" font-size="12" fill="#f8fafc" font-family="monospace">pet_id</text>
    <text x="318" y="59" text-anchor="end" font-size="11" fill="#94a3b8">BIGINT IDENTITY</text>

    <rect x="12" y="70" width="30" height="15" rx="3" fill="#d97706"/>
    <text x="27" y="81" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">UQ1</text>
    <text x="49" y="82" font-size="12" fill="#f8fafc" font-family="monospace">external_key</text>
    <text x="318" y="82" text-anchor="end" font-size="11" fill="#94a3b8">UUID</text>

    <rect x="12" y="93" width="28" height="15" rx="3" fill="#db2777"/>
    <text x="26" y="104" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">FK1</text>
    <text x="47" y="105" font-size="12" fill="#f8fafc" font-family="monospace">owner_id</text>
    <text x="318" y="105" text-anchor="end" font-size="11" fill="#f472b6">BIGINT (user_profile)</text>

    <text x="47" y="128" font-size="12" fill="#cbd5e1" font-family="monospace">pet_name</text>
    <text x="318" y="128" text-anchor="end" font-size="11" fill="#94a3b8">VARCHAR(100)</text>

    <text x="47" y="151" font-size="12" fill="#cbd5e1" font-family="monospace">species</text>
    <text x="318" y="151" text-anchor="end" font-size="11" fill="#94a3b8">VARCHAR(50)</text>

    <text x="47" y="174" font-size="12" fill="#94a3b8" font-family="monospace">breed</text>
    <text x="318" y="174" text-anchor="end" font-size="11" fill="#64748b">VARCHAR(100) NULL</text>

    <text x="47" y="197" font-size="12" fill="#cbd5e1" font-family="monospace">color_markings</text>
    <text x="318" y="197" text-anchor="end" font-size="11" fill="#94a3b8">VARCHAR(255)</text>

    <text x="47" y="220" font-size="12" fill="#94a3b8" font-family="monospace">collar_description</text>
    <text x="318" y="220" text-anchor="end" font-size="11" fill="#64748b">VARCHAR(255) NULL</text>

    <text x="47" y="243" font-size="12" fill="#cbd5e1" font-family="monospace">is_microchipped</text>
    <text x="318" y="243" text-anchor="end" font-size="11" fill="#94a3b8">BOOLEAN</text>

    <text x="47" y="266" font-size="12" fill="#38bdf8" font-family="monospace">photo_url</text>
    <text x="318" y="266" text-anchor="end" font-size="11" fill="#38bdf8">VARCHAR(1024) [Cloud]</text>

    <text x="47" y="289" font-size="12" fill="#cbd5e1" font-family="monospace">created</text>
    <text x="318" y="289" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <text x="47" y="312" font-size="12" fill="#cbd5e1" font-family="monospace">updated</text>
    <text x="318" y="312" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <rect x="8" y="325" width="314" height="25" rx="4" fill="#0f172a"/>
    <text x="165" y="342" text-anchor="middle" font-size="10" fill="#34d399">Registered Pet Profile (Animal Traits)</text>
  </g>

  <!-- ================= ENTITY 3: INCIDENT_REPORT ================= -->
  <g transform="translate(930, 140)" filter="url(#shadow)">
    <rect width="340" height="390" rx="8" fill="#1e293b" stroke="#334155" stroke-width="1.5"/>
    <rect width="340" height="38" rx="8" fill="url(#grad-incident)"/>
    <rect y="30" width="340" height="8" fill="#f59e0b"/>
    <text x="170" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#ffffff" letter-spacing="1">INCIDENT_REPORT</text>

    <!-- Attributes -->
    <rect x="12" y="47" width="26" height="15" rx="3" fill="#0284c7"/>
    <text x="25" y="58" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">PK</text>
    <text x="45" y="59" font-size="12" fill="#f8fafc" font-family="monospace">incident_report_id</text>
    <text x="328" y="59" text-anchor="end" font-size="11" fill="#94a3b8">BIGINT IDENTITY</text>

    <rect x="12" y="70" width="30" height="15" rx="3" fill="#d97706"/>
    <text x="27" y="81" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">UQ1</text>
    <text x="49" y="82" font-size="12" fill="#f8fafc" font-family="monospace">external_key</text>
    <text x="328" y="82" text-anchor="end" font-size="11" fill="#94a3b8">UUID</text>

    <rect x="12" y="93" width="28" height="15" rx="3" fill="#db2777"/>
    <text x="26" y="104" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">FK1</text>
    <text x="47" y="105" font-size="12" fill="#f8fafc" font-family="monospace">pet_id</text>
    <text x="328" y="105" text-anchor="end" font-size="11" fill="#f472b6">BIGINT (pet_id)</text>

    <text x="47" y="128" font-size="12" fill="#cbd5e1" font-family="monospace">pet_name</text>
    <text x="328" y="128" text-anchor="end" font-size="11" fill="#94a3b8">VARCHAR(100) [Copy]</text>

    <text x="47" y="151" font-size="12" fill="#cbd5e1" font-family="monospace">last_seen_timestamp</text>
    <text x="328" y="151" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <text x="47" y="174" font-size="12" fill="#cbd5e1" font-family="monospace">last_seen_latitude</text>
    <text x="328" y="174" text-anchor="end" font-size="11" fill="#94a3b8">DOUBLE PRECISION</text>

    <text x="47" y="197" font-size="12" fill="#cbd5e1" font-family="monospace">last_seen_longitude</text>
    <text x="328" y="197" text-anchor="end" font-size="11" fill="#94a3b8">DOUBLE PRECISION</text>

    <text x="47" y="220" font-size="12" fill="#94a3b8" font-family="monospace">last_seen_address</text>
    <text x="328" y="220" text-anchor="end" font-size="11" fill="#64748b">VARCHAR(255) NULL</text>

    <text x="47" y="243" font-size="12" fill="#fbbf24" font-family="monospace">status</text>
    <text x="328" y="243" text-anchor="end" font-size="11" fill="#fbbf24">VARCHAR(30) [Enum]</text>

    <text x="47" y="266" font-size="12" fill="#94a3b8" font-family="monospace">resolution_notes</text>
    <text x="328" y="266" text-anchor="end" font-size="11" fill="#64748b">TEXT NULL</text>

    <text x="47" y="289" font-size="12" fill="#cbd5e1" font-family="monospace">created</text>
    <text x="328" y="289" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <text x="47" y="312" font-size="12" fill="#cbd5e1" font-family="monospace">updated</text>
    <text x="328" y="312" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <rect x="8" y="328" width="324" height="25" rx="4" fill="#0f172a"/>
    <text x="170" y="345" text-anchor="middle" font-size="10" fill="#fbbf24">STATUS: ACTIVE_SEARCH | REUNITED | CLOSED</text>

    <rect x="8" y="357" width="324" height="22" rx="4" fill="#0f172a"/>
    <text x="170" y="372" text-anchor="middle" font-size="9.5" fill="#f59e0b">FK1: ON DELETE CASCADE (pet_id)</text>
  </g>

  <!-- ================= ENTITY 4: SQUAD ================= -->
  <g transform="translate(480, 560)" filter="url(#shadow)">
    <rect width="330" height="210" rx="8" fill="#1e293b" stroke="#334155" stroke-width="1.5"/>
    <rect width="330" height="38" rx="8" fill="url(#grad-squad)"/>
    <rect y="30" width="330" height="8" fill="#6366f1"/>
    <text x="165" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#ffffff" letter-spacing="1">SQUAD</text>

    <!-- Attributes -->
    <rect x="12" y="47" width="26" height="15" rx="3" fill="#0284c7"/>
    <text x="25" y="58" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">PK</text>
    <text x="45" y="59" font-size="12" fill="#f8fafc" font-family="monospace">squad_id</text>
    <text x="318" y="59" text-anchor="end" font-size="11" fill="#94a3b8">BIGINT IDENTITY</text>

    <rect x="12" y="70" width="28" height="15" rx="3" fill="#db2777"/>
    <text x="26" y="81" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">FK1</text>
    <rect x="43" y="70" width="30" height="15" rx="3" fill="#d97706"/>
    <text x="58" y="81" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">UQ1</text>
    <text x="80" y="82" font-size="12" fill="#f8fafc" font-family="monospace">user_id</text>
    <text x="318" y="82" text-anchor="end" font-size="11" fill="#f472b6">BIGINT (user_profile)</text>

    <rect x="12" y="93" width="28" height="15" rx="3" fill="#db2777"/>
    <text x="26" y="104" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">FK2</text>
    <rect x="43" y="93" width="30" height="15" rx="3" fill="#d97706"/>
    <text x="58" y="104" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">UQ1</text>
    <text x="80" y="105" font-size="12" fill="#f8fafc" font-family="monospace">incident_report_id</text>
    <text x="318" y="105" text-anchor="end" font-size="11" fill="#f472b6">BIGINT (incident)</text>

    <text x="45" y="128" font-size="12" fill="#cbd5e1" font-family="monospace">joined</text>
    <text x="318" y="128" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <text x="45" y="151" font-size="12" fill="#cbd5e1" font-family="monospace">is_active</text>
    <text x="318" y="151" text-anchor="end" font-size="11" fill="#94a3b8">BOOLEAN DEFAULT TRUE</text>

    <rect x="8" y="165" width="314" height="35" rx="4" fill="#0f172a"/>
    <text x="165" y="179" text-anchor="middle" font-size="9.5" fill="#a5b4fc">FK1, FK2: ON DELETE CASCADE</text>
    <text x="165" y="193" text-anchor="middle" font-size="9.5" fill="#fbbf24">UQ1: Composite UNIQUE (user_id, incident_report_id)</text>
  </g>

  <!-- ================= ENTITY 5: SIGHTING ================= -->
  <g transform="translate(930, 580)" filter="url(#shadow)">
    <rect width="340" height="390" rx="8" fill="#1e293b" stroke="#334155" stroke-width="1.5"/>
    <rect width="340" height="38" rx="8" fill="url(#grad-sighting)"/>
    <rect y="30" width="340" height="8" fill="#14b8a6"/>
    <text x="170" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#ffffff" letter-spacing="1">SIGHTING</text>

    <!-- Attributes -->
    <rect x="12" y="47" width="26" height="15" rx="3" fill="#0284c7"/>
    <text x="25" y="58" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">PK</text>
    <text x="45" y="59" font-size="12" fill="#f8fafc" font-family="monospace">sighting_id</text>
    <text x="328" y="59" text-anchor="end" font-size="11" fill="#94a3b8">BIGINT IDENTITY</text>

    <rect x="12" y="70" width="30" height="15" rx="3" fill="#d97706"/>
    <text x="27" y="81" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">UQ1</text>
    <text x="49" y="82" font-size="12" fill="#f8fafc" font-family="monospace">external_key</text>
    <text x="328" y="82" text-anchor="end" font-size="11" fill="#94a3b8">UUID</text>

    <rect x="12" y="93" width="28" height="15" rx="3" fill="#db2777"/>
    <text x="26" y="104" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">FK1</text>
    <text x="47" y="105" font-size="12" fill="#f8fafc" font-family="monospace">incident_report_id</text>
    <text x="328" y="105" text-anchor="end" font-size="11" fill="#f472b6">BIGINT (incident)</text>

    <rect x="12" y="116" width="28" height="15" rx="3" fill="#db2777"/>
    <text x="26" y="127" text-anchor="middle" font-size="9" font-weight="bold" fill="#ffffff">FK2</text>
    <text x="47" y="128" font-size="12" fill="#f8fafc" font-family="monospace">spotter_id</text>
    <text x="328" y="128" text-anchor="end" font-size="11" fill="#f472b6">BIGINT (user_profile)</text>

    <text x="47" y="151" font-size="12" fill="#2dd4bf" font-family="monospace">photo_url</text>
    <text x="328" y="151" text-anchor="end" font-size="11" fill="#2dd4bf">VARCHAR(1024) [Cloud]</text>

    <text x="47" y="174" font-size="12" fill="#cbd5e1" font-family="monospace">sighting_timestamp</text>
    <text x="328" y="174" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <text x="47" y="197" font-size="12" fill="#cbd5e1" font-family="monospace">latitude</text>
    <text x="328" y="197" text-anchor="end" font-size="11" fill="#94a3b8">DOUBLE PRECISION</text>

    <text x="47" y="220" font-size="12" fill="#cbd5e1" font-family="monospace">longitude</text>
    <text x="328" y="220" text-anchor="end" font-size="11" fill="#94a3b8">DOUBLE PRECISION</text>

    <text x="47" y="243" font-size="12" fill="#94a3b8" font-family="monospace">location_description</text>
    <text x="328" y="243" text-anchor="end" font-size="11" fill="#64748b">VARCHAR(255) NULL</text>

    <text x="47" y="266" font-size="12" fill="#5eead4" font-family="monospace">direction</text>
    <text x="328" y="266" text-anchor="end" font-size="11" fill="#5eead4">VARCHAR(20) [Enum]</text>

    <text x="47" y="289" font-size="12" fill="#94a3b8" font-family="monospace">direction_notes</text>
    <text x="328" y="289" text-anchor="end" font-size="11" fill="#64748b">VARCHAR(255) NULL</text>

    <text x="47" y="312" font-size="12" fill="#94a3b8" font-family="monospace">notes</text>
    <text x="328" y="312" text-anchor="end" font-size="11" fill="#64748b">TEXT NULL</text>

    <text x="47" y="335" font-size="12" fill="#cbd5e1" font-family="monospace">created</text>
    <text x="328" y="335" text-anchor="end" font-size="11" fill="#94a3b8">TIMESTAMPTZ</text>

    <rect x="8" y="348" width="324" height="32" rx="4" fill="#0f172a"/>
    <text x="170" y="362" text-anchor="middle" font-size="9.5" fill="#5eead4">FK1: CASCADE (incident) • FK2: RESTRICT (spotter)</text>
    <text x="170" y="374" text-anchor="middle" font-size="9" fill="#94a3b8">Direction: NORTH..NORTHWEST, STATIONARY, UNKNOWN</text>
  </g>

  <!-- ================= NOTATION KEY & ARCHITECTURE BOX ================= -->
  <g transform="translate(50, 460)" filter="url(#shadow)">
    <rect width="380" height="510" rx="8" fill="#0f172a" stroke="#1e293b" stroke-width="1.5"/>
    <text x="24" y="35" font-size="14" font-weight="bold" fill="#f8fafc" letter-spacing="1">RELATIONAL ARCHITECTURE &amp; NOTATION KEY</text>
    <line x1="24" y1="46" x2="356" y2="46" stroke="#334155" stroke-width="1"/>

    <!-- Key Definitions -->
    <rect x="24" y="60" width="28" height="16" rx="3" fill="#0284c7"/>
    <text x="38" y="72" text-anchor="middle" font-size="10" font-weight="bold" fill="#ffffff">PK</text>
    <text x="60" y="73" font-size="11.5" fill="#cbd5e1">Primary Key (Surrogate BIGINT IDENTITY - un-numbered)</text>

    <rect x="24" y="86" width="34" height="16" rx="3" fill="#d97706"/>
    <text x="41" y="98" text-anchor="middle" font-size="10" font-weight="bold" fill="#ffffff">UQ1</text>
    <text x="66" y="99" font-size="11.5" fill="#cbd5e1">Unique Constraint 1 (Public UUID external_key)</text>

    <rect x="24" y="112" width="34" height="16" rx="3" fill="#d97706"/>
    <text x="41" y="124" text-anchor="middle" font-size="10" font-weight="bold" fill="#ffffff">UQ2</text>
    <text x="66" y="125" font-size="11.5" fill="#cbd5e1">Unique Constraint 2 (OAuth Provider subject key)</text>

    <rect x="24" y="138" width="34" height="16" rx="3" fill="#d97706"/>
    <text x="41" y="150" text-anchor="middle" font-size="10" font-weight="bold" fill="#ffffff">UQ3</text>
    <text x="66" y="151" font-size="11.5" fill="#cbd5e1">Unique Constraint 3 (Verified Account Email)</text>

    <rect x="24" y="164" width="32" height="16" rx="3" fill="#db2777"/>
    <text x="40" y="176" text-anchor="middle" font-size="10" font-weight="bold" fill="#ffffff">FK1</text>
    <text x="64" y="177" font-size="11.5" fill="#cbd5e1">Foreign Key 1 (Target parent reference)</text>

    <rect x="24" y="190" width="32" height="16" rx="3" fill="#db2777"/>
    <text x="40" y="202" text-anchor="middle" font-size="10" font-weight="bold" fill="#ffffff">FK2</text>
    <text x="64" y="203" font-size="11.5" fill="#cbd5e1">Foreign Key 2 (Secondary parent reference)</text>

    <line x1="24" y1="220" x2="356" y2="220" stroke="#334155" stroke-width="1"/>

    <text x="24" y="242" font-size="11" fill="#94a3b8">Crow's Foot: ||--o{ = One to Zero-or-More (Strict 3NF)</text>
    <text x="24" y="266" font-size="11" fill="#94a3b8">Option A: Direct Cloud Photo URLs on PetId &amp; Sighting</text>
    <text x="24" y="290" font-size="11" fill="#94a3b8">Kotlin JPA: Mapped via @Entity, @Table, @Enumerated</text>
    <text x="24" y="314" font-size="11" fill="#94a3b8">Target Database: PostgreSQL 16+ (H2 in Postgres mode)</text>
    <text x="24" y="338" font-size="11" fill="#94a3b8">Branching Standard: Hierarchical Slashes (feature/entities)</text>

    <line x1="24" y1="355" x2="356" y2="355" stroke="#334155" stroke-width="1"/>

    <!-- Legend Summary Box -->
    <rect x="18" y="370" width="344" height="125" rx="6" fill="#1e293b"/>
    <text x="28" y="390" font-size="11.5" font-weight="bold" fill="#38bdf8">Key Architecture Rules:</text>
    <text x="28" y="410" font-size="10" fill="#cbd5e1">• Pet_Id separates biological pet identity from search alerts</text>
    <text x="28" y="428" font-size="10" fill="#cbd5e1">• Incident_Report copies pet_name for historical integrity</text>
    <text x="28" y="446" font-size="10" fill="#cbd5e1">• Squad joins volunteers with composite UQ(user, incident)</text>
    <text x="28" y="464" font-size="10" fill="#cbd5e1">• Sighting tracks movement direction &amp; evidence photo URL</text>
    <text x="28" y="482" font-size="10" fill="#cbd5e1">• Corroboration entity removed per product streamlining</text>
  </g>
</svg>"""

    output_path = r"C:\Users\Tisse\deep-dive\java-kotlin\projects\pet-amber\docs\img\erd.svg"
    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    with open(output_path, "w", encoding="utf-8") as f:
        f.write(svg_content)
    print(f"SVG successfully written to {output_path}")

if __name__ == "__main__":
    generate_svg()
