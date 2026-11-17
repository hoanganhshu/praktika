ALTER TABLE activity_contents
    ADD COLUMN activity_type VARCHAR(50);

CREATE INDEX idx_activity_contents_activity_type ON activity_contents(activity_type);

COMMENT ON COLUMN activity_contents.activity_type IS
    'Renderer/activity kind such as VOCABULARY, GRAMMAR, READING, LISTENING or SPEAKING.';
