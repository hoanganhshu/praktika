ALTER TABLE course_levels RENAME TO reference_course_levels;
ALTER TABLE lessons RENAME TO reference_lessons;
ALTER INDEX idx_lessons_level_position RENAME TO idx_reference_lessons_level_position;

COMMENT ON TABLE reference_course_levels IS 'Reference-only level metadata imported from a third-party course map; not Meliya primary curriculum.';
COMMENT ON TABLE reference_lessons IS 'Reference-only lesson metadata imported from a third-party course map; not Meliya primary curriculum.';
