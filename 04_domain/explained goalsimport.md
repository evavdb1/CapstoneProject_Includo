# ODS Import Documentation - Goals

## File Format
- **File type:** `.ods` (LibreOffice Calc / OpenDocument Spreadsheet)
- **Max size:** 10MB
- **Actual sheet names in your file:**
    - Sheet 1: "ontwikkelingsdoelen TB-T2-T7"
    - Sheet 2: "leerdoelen GC & BuO"

---

## Column Structure (Both Sheets)

| Column | Name | Required | Example | Notes |
|--------|------|------|---------|-------|
| A (0) | doel_id | Yes | T2_CT_001 | Unique goal ID |
| B (1) | Doel | Yes | De leerling kan... | Goal description |
| C (2) | domein | Yes | Nederlands | Domain |
| D (3) | subdomein | No | Lezen | Subdomain |
| E (4) | type_doel | No | *(ignored)* | Set from sheet name |
| F (5) | onderwijsniveau | No | Lager | Education level |
| G (6) | type | No | Type 2 | Goal type |
| H (7) | bron | No | Vlaanderen | Source (default) |
| I (8) | actief | No | ja/nee | Active status |

---

## Key Differences from Original Plan

### HAS "actief" Column
- Column I (8): "ja" or "nee"
- Maps to Goal.actief boolean
- "ja" → true, anything else → false

### Sheet Names Are Specific
- Not just "Leerdoelen" and "Ontwikkelingsdoelen"
- **Actual names:**
    - "ontwikkelingsdoelen TB-T2-T7"
    - "leerdoelen GC & BuO"
- Import service finds sheets by partial name match (case-insensitive)

### type_doel Column Ignored
- Column E (4) has type_doel value in file
- **Import ignores this** and sets based on sheet name:
    - "ontwikkelingsdoelen..." → `typeDoel = "Ontwikkelingsdoel"`
    - "leerdoelen..." → `typeDoel = "Leerdoel"`

---

## Example Data from Your File

### Sheet 1: "ontwikkelingsdoelen T2-T1-T7-T8"

| doel_id | Doel | domein | subdomein | type_doel | onderwijsniveau | type | bron | actief |
|---------|------|--------|-----------|-----------|-----------------|------|------|--------|
| T2_CT_001 | ervaart/herkent/ reageert op vertrouwde personen. | Communicatie & Taal | communicatieve vaardigheden | Ontwikkelingsdoel | Lager | Type 2 | EindTermen Vlaanderen | ja |
| T2_CT_002 | ervaart/herkent/ onderscheidt/reageert op alledaagse situaties. | Communicatie & Taal | communicatieve vaardigheden | Ontwikkelingsdoel | Lager | Type 2 | EindTermen Vlaanderen | ja |

### Sheet 2: "leerdoelen GC & BuO"

| doel_id | Doel | domein | subdomein | type_doel | onderwijsniveau | type | bron | actief |
|---------|------|--------|-----------|-----------|-----------------|------|------|--------|
| GC4_4.1.1 | De leerlingen kennen de naam en de ligging van... | Aardrijkskunde | Topografisch referentiekader | Leerdoel | 4de leerjaar | GC_BuO | Onderwijs Vlaanderen | ja |
| GC4_4.1.2 | De leerlingen kennen de volgende begrippen... | Aardrijkskunde | Relatieve en absolute ligging | Leerdoel | 4de leerjaar | GC_BuO | Onderwijs Vlaanderen | ja |

---

## Import Process

### 1. Upload Your ODS File

```bash
POST /api/goals/import
Authorization: Bearer <ADMIN_TOKEN>
Content-Type: multipart/form-data

Form Data:
- file: leerdoelen_eindwerk.ods
```

### 2. Import Result

```json
{
  "success": true,
  "totalImported": 1247,
  "leerdoelenCount": 892,
  "ontwikkelingsdoelenCount": 355,
  "message": "Successfully imported 1247 goals"
}
```

---

## How Import Maps Your Data

```
Your ODS File:
├── Sheet: "ontwikkelingsdoelen TB-T2-T7"
│   ├── Row: T2_CT_001 | ervaart/herkent... | Communicatie & Taal | ... | ja
│   └── Maps to:
│       ├── doelId: T2_CT_001
│       ├── doel: "ervaart/herkent..."
│       ├── domein: "Communicatie & Taal"
│       ├── typeDoel: "Ontwikkelingsdoel" (from sheet name, NOT column)
│       ├── actief: true (from "ja")
│       ├── isCustom: false (government goal)
│       └── titel: null (no titel column in file)
│
└── Sheet: "leerdoelen GC & BuO"
    ├── Row: GC4_4.1.1 | De leerlingen kennen... | Aardrijkskunde | ... | ja
    └── Maps to:
        ├── doelId: GC4_4.1.1
        ├── doel: "De leerlingen kennen..."
        ├── domein: "Aardrijkskunde"
        ├── typeDoel: "Leerdoel" (from sheet name, NOT column)
        ├── actief: true (from "ja")
        ├── isCustom: false (government goal)
        └── titel: null
```

---

## Re-importing

### Delete Existing Government Goals
```bash
DELETE /api/goals/import
Authorization: Bearer <ADMIN_TOKEN>
```

**Safe:**
- Only deletes government goals (`isCustom = false`)
- Keeps all custom goals created by users
- Ready for re-import with updated ODS file

---

## Validation Rules

### Required Fields
- doel_id (Column A)
- Doel (Column B)
- domein (Column C)

### Auto-Set Fields
- `typeDoel` - Set from sheet name (ignores column E)
- `bron` - Defaults to "Vlaanderen" if empty
- `isCustom` - Always false for imported goals
- `actief` - From column I: "ja" → true, else → false
- `titel` - Always null (column doesn't exist in your file)

### Errors

**"doel_id is required at row X"**
- Column A is empty

**"Doel is required at row X"**
- Column B (description) is empty

**"domein is required at row X"**
- Column C is empty

**"File must be .ods format"**
- Upload LibreOffice Calc format, not Excel

**"Sheet containing 'ontwikkelingsdoelen' not found"**
- Missing first sheet

**"Sheet containing 'leerdoelen' not found"**
- Missing second sheet

---

## Testing the Import

### Using Postman

1. **Set up request:**
    - Method: POST
    - URL: `http://localhost:8080/api/goals/import`
    - Headers:
        - `Authorization: Bearer <your-admin-token>`
    - Body:
        - Type: form-data
        - Key: `file` (type: File)
        - Value: Select your `leerdoelen_eindwerk.ods`

2. **Send request**

3. **Check response:**
```json
{
  "success": true,
  "totalImported": 1247,
  "leerdoelenCount": 892,
  "ontwikkelingsdoelenCount": 355,
  "message": "Successfully imported 1247 goals"
}
```

4. **Verify in database:**
```bash
# Login as admin
POST /api/auth/login {"username":"admin","password":"admin123"}

# Count goals
GET /api/goals/count
# Should return: 1247

# Count by type
GET /api/goals/government/count
# Should return: 1247

GET /api/goals/custom/count
# Should return: 0 (no custom goals yet)
```

---
