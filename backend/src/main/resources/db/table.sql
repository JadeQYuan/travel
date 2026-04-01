
-- Itineraries table
CREATE TABLE IF NOT EXISTS itineraries (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    customer_name TEXT NOT NULL,
    contact_phone TEXT NOT NULL,
    travel_person_count INTEGER NOT NULL,
    travel_date TEXT NOT NULL,
    important_notes TEXT,
    code TEXT
);

CREATE INDEX IF NOT EXISTS idx_itineraries_code ON itineraries (code);

-- Itinerary details table
CREATE TABLE IF NOT EXISTS itinerary_details (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    itinerary_id INTEGER NOT NULL,
    travel_date TEXT NOT NULL,
    itinerary_info TEXT,
    accommodation_area TEXT,
    vouchers TEXT,
    remarks TEXT
);

CREATE INDEX IF NOT EXISTS idx_details_itinerary ON itinerary_details (itinerary_id);

-- Travel contracts table
CREATE TABLE IF NOT EXISTS travel_contracts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    reserved_phone TEXT,
    party_a_representative TEXT,
    travel_person_count INTEGER,
    contact_phone TEXT,
    email TEXT,
    travel_date TEXT,
    travel_days INTEGER,
    party_b TEXT,
    total_amount DECIMAL(10,2),
    amount_in_words TEXT,
    received_amount DECIMAL(10,2),
    unpaid_amount DECIMAL(10,2),
    cost_included TEXT,
    cost_excluded TEXT,
    travel_notes TEXT,
    cancellation_policy TEXT,
    code TEXT,
    signature TEXT,
    passport_image TEXT,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_contracts_code ON travel_contracts (code);

-- Travel contract details table
CREATE TABLE IF NOT EXISTS travel_contract_details (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    contract_id INTEGER NOT NULL,
    travel_date TEXT,
    itinerary_info TEXT,
    accommodation_area TEXT
);

CREATE INDEX IF NOT EXISTS idx_contract_details_contract ON travel_contract_details (contract_id);
