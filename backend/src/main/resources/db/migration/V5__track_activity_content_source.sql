ALTER TABLE activity_contents
    ADD COLUMN source_reference VARCHAR(255);

COMMENT ON COLUMN activity_contents.source_reference IS
    'Local export file or first-party authoring reference used to populate content.';
