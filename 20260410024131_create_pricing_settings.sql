/*
  # Create pricing settings table

  ## Summary
  Creates a table to store carpet cleaning pricing configuration.

  ## New Tables
  - `pricing_settings`
    - `id` (uuid, primary key)
    - `price_per_sqm` (numeric) - price charged per square meter
    - `minimum_charge` (numeric) - minimum charge per job
    - `currency_symbol` (text) - currency symbol to display (default £)
    - `updated_at` (timestamp) - last updated time

  ## Security
  - RLS enabled
  - Authenticated users can read and update settings
  - Public (anon) can read settings for the calculator to work without login
*/

CREATE TABLE IF NOT EXISTS pricing_settings (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  price_per_sqm numeric NOT NULL DEFAULT 3.50,
  minimum_charge numeric NOT NULL DEFAULT 0,
  currency_symbol text NOT NULL DEFAULT '£',
  updated_at timestamptz DEFAULT now()
);

ALTER TABLE pricing_settings ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Anyone can read pricing settings"
  ON pricing_settings FOR SELECT
  TO anon, authenticated
  USING (true);

CREATE POLICY "Authenticated users can update pricing settings"
  ON pricing_settings FOR UPDATE
  TO authenticated
  USING (true)
  WITH CHECK (true);

CREATE POLICY "Authenticated users can insert pricing settings"
  ON pricing_settings FOR INSERT
  TO authenticated
  WITH CHECK (true);

INSERT INTO pricing_settings (price_per_sqm, minimum_charge, currency_symbol)
VALUES (3.50, 0, '£')
ON CONFLICT DO NOTHING;
