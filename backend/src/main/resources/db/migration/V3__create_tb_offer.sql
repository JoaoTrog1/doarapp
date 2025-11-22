CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS btree_gist;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE tb_offer(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    location geography(Point, 4326) NOT NULL,
    offer_category VARCHAR(255) NOT NULL,
    offer_status VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

    owner_id UUID NOT NULL,

    CONSTRAINT fk_tb_offer_tb_user
        FOREIGN KEY(owner_id)
        REFERENCES tb_user(id)
);

CREATE INDEX idx_offer_location ON tb_offer USING GIST (location);
CREATE INDEX idx_offer_name_trgm ON tb_offer USING GIN (name gin_trgm_ops);
CREATE INDEX idx_offer_owner_id ON tb_offer(owner_id);
CREATE INDEX idx_offer_category ON tb_offer(offer_category);
