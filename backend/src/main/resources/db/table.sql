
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
