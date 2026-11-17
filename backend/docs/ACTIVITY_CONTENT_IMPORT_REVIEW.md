# Activity content import review

Reviewed source: `praktika_local/api_export/activity_contents`.

## What was imported

- 168 activity response records were scanned.
- 79 HTTP 200 bodies were stored in `activity_contents.content` as JSONB.
- The source activity kind is stored in `activity_contents.activity_type`.
- Each imported record has `content_status = PARTIAL`, `source_type = SOURCE_EXPORT`, and its local file name in `source_reference`.
- 89 HTTP 400 records were not stored as content and remain `MISSING`.

| Activity kind | Imported partial bodies |
| --- | ---: |
| Vocabulary | 24 |
| Grammar | 16 |
| Reading | 30 |
| Listening | 3 |
| Speaking | 6 |

The 79 bodies all expose only `status`, `lexis`, and `grammar`. They contain 258 lexis entries across 53 activities and 26 grammar entries across 26 activities. This means they are useful as enrichment metadata, not as complete runnable lesson definitions.

## What remains unavailable

- 89 activities return HTTP 400 from the captured source request; they must not be treated as complete content.
- The 48 reading/listening material records are metadata references only; their detailed passage, audio, transcript and question body are not available here.
- The pilot session was created successfully but session-content retrieval returned 404, so session output was not imported.
- There is no complete dialogue/script, answer key, assessment rubric, audio URL/file or interaction sequence for a production reading/listening/speaking flow.

## Meliya implementation decision

`activity_contents` remains a flexible JSONB contract: each new first-party activity can use an appropriate body schema by `activity_type`. This avoids forcing a rigid exercise model while making the current imported metadata traceable and replaceable. Before production, replace the source-export bodies with Meliya-authored/licensed content and assets.
